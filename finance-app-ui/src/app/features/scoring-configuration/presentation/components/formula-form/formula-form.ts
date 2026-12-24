import { DecimalPipe, JsonPipe } from '@angular/common';
import {
  Component,
  computed,
  effect,
  inject,
  input,
  output,
  signal,
  untracked,
} from '@angular/core';
import { takeUntilDestroyed, toSignal } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import {
  CreateFormulaInput,
  Formula,
  FormulaImplementationKey,
  MAX_FORMULA_VERSION,
} from '../../../domain/models/formula';
import { FORMULA_TEMPLATES, getFormulaTemplate } from '../../../domain/models/formula-template';
import {
  EXPRESSION_LANGUAGE,
  ExpressionToken,
  VARIABLE_GROUPS,
  expressionSchema,
  parseExpression,
  tokenLabel,
  tokenizeExpression,
  variableDefinition,
} from '../../../domain/models/formula-expression';
import {
  formulaImplementation,
  formulaSchema,
  formulaText,
  formulaVersion,
  parseFormulaSchema,
} from '../../forms/formula.validators';

interface EditorSnapshot {
  readonly tokens: readonly ExpressionToken[];
  readonly cursor: number;
  readonly expression: string;
  readonly schema: string;
  readonly preserve: boolean;
}
@Component({
  selector: 'app-formula-form',
  imports: [ReactiveFormsModule, JsonPipe, DecimalPipe],
  templateUrl: './formula-form.html',
  styleUrl: './formula-form.scss',
})
export class FormulaForm {
  private readonly builder = inject(FormBuilder).nonNullable;
  readonly source = input<Formula | null>(null);
  readonly existing = input<readonly Formula[]>([]);
  readonly version = input(1);
  readonly resetKey = input(0);
  readonly busy = input(false);
  readonly blocked = input(false);
  readonly error = input<string | null>(null);
  readonly save = output<CreateFormulaInput>();
  readonly cancel = output<void>();
  readonly edited = output<void>();
  protected readonly templates = FORMULA_TEMPLATES;
  protected readonly maximumVersion = MAX_FORMULA_VERSION;
  protected readonly groups = VARIABLE_GROUPS.map((group) => ({
    label: group.label,
    variables: group.names.map((name) => variableDefinition(name)!),
  }));
  protected readonly operations = [
    { value: '+', label: 'Cộng' },
    { value: '-', label: 'Trừ' },
    { value: '*', label: 'Nhân' },
    { value: '/', label: 'Chia' },
    { value: '(', label: 'Mở ngoặc' },
    { value: ')', label: 'Đóng ngoặc' },
  ];
  protected readonly tokenLabel = tokenLabel;
  protected readonly tokens = signal<readonly ExpressionToken[]>([]);
  protected readonly cursor = signal(0);
  protected readonly preserveSource = signal(false);
  protected readonly pendingAction = signal<'sample' | 'clear' | null>(null);
  protected readonly constant = signal('');
  protected readonly constantError = signal('');
  protected readonly editorFeedback = signal('');
  protected readonly submitted = signal(false);
  protected readonly past = signal<readonly EditorSnapshot[]>([]);
  protected readonly future = signal<readonly EditorSnapshot[]>([]);
  protected readonly sampleValues = signal<Readonly<Record<string, string>>>({});
  protected readonly previewResult = signal<number | null>(null);
  protected readonly previewError = signal('');
  protected readonly form = this.builder.group({
    code: ['', formulaText(100)],
    version: this.builder.control<number | null>(1, [
      Validators.required,
      Validators.min(1),
      Validators.max(MAX_FORMULA_VERSION),
      formulaVersion,
    ]),
    implementationKey: ['', [Validators.required, formulaImplementation]],
    expression: ['', formulaText()],
    inputSchema: ['{ "type": "object", "properties": {} }', formulaSchema],
    description: [''],
  });
  private readonly values = toSignal(this.form.valueChanges, {
    initialValue: this.form.getRawValue(),
  });
  protected readonly template = computed(() =>
    getFormulaTemplate(this.values().implementationKey ?? ''),
  );
  protected readonly schema = computed(() => {
    try {
      return parseFormulaSchema(this.values().inputSchema ?? '');
    } catch {
      return null;
    }
  });
  protected readonly analysis = computed(() => {
    try {
      return { parsed: parseExpression(this.values().expression ?? ''), message: '' };
    } catch (error) {
      return {
        parsed: null,
        message: error instanceof Error ? error.message : 'Công thức chưa hoàn chỉnh.',
      };
    }
  });
  protected readonly legacyOnly = computed(() => this.preserveSource() && !this.analysis().parsed);
  protected readonly previewAllowed = computed(
    () =>
      !!this.analysis().parsed &&
      (!this.preserveSource() || this.schema()?.['x-expressionLanguage'] === EXPRESSION_LANGUAGE),
  );
  protected readonly usedVariables = computed(
    () => this.analysis().parsed?.variables.map((name) => variableDefinition(name)!) ?? [],
  );

  constructor() {
    effect(() => {
      const source = this.source(),
        version = this.version();
      this.resetKey();
      untracked(() => {
        let tokens: readonly ExpressionToken[] = [];
        try {
          tokens = tokenizeExpression(source?.expression ?? '');
        } catch {
          /* Keep the original source verbatim until explicitly replaced. */
        }
        this.tokens.set(tokens);
        this.cursor.set(tokens.length);
        this.preserveSource.set(source !== null);
        this.pendingAction.set(null);
        this.constant.set('');
        this.constantError.set('');
        this.editorFeedback.set('');
        this.submitted.set(false);
        this.past.set([]);
        this.future.set([]);
        this.sampleValues.set({});
        this.resetPreview();
        this.form.reset({
          code: source?.code ?? '',
          version,
          implementationKey: source?.implementationKey ?? '',
          expression: source?.expression ?? '',
          inputSchema: JSON.stringify(
            source?.inputSchema ?? { type: 'object', properties: {} },
            null,
            2,
          ),
          description: source?.description ?? '',
        });
      });
    });
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => this.edited.emit());
  }

  protected chooseType(key: string): void {
    if (this.locked()) return;
    const template = getFormulaTemplate(key);
    if (!template) return;
    const current = this.form.getRawValue(),
      previous = getFormulaTemplate(current.implementationKey);
    const suggestCode =
      !current.code.trim() ||
      (!this.source() && !this.form.controls.code.dirty && current.code === previous?.code);
    const code = suggestCode ? template.code : current.code;
    const versions = this.existing()
      .filter((formula) => formula.code === code)
      .map((formula) => formula.version);
    const nextVersion = Math.max(0, ...versions) + 1;
    this.form.patchValue({
      implementationKey: key,
      code,
      version:
        !this.source() && !this.form.controls.version.dirty && nextVersion <= MAX_FORMULA_VERSION
          ? nextVersion
          : current.version,
    });
    if (this.source() && key !== current.implementationKey)
      this.updateEditor(this.tokens(), this.cursor());
    this.form.markAsDirty();
    this.resetPreview();
  }
  protected insertVariable(name: string, element: HTMLElement): void {
    if (variableDefinition(name)) this.insert([{ kind: 'variable', value: name }], element);
  }
  protected insertSymbol(value: string, element: HTMLElement): void {
    if (this.operations.some((operation) => operation.value === value))
      this.insert([{ kind: 'symbol', value }], element);
  }
  protected insertConstant(element: HTMLElement): void {
    if (this.locked()) return;
    const value = this.constant().trim().replace(',', '.');
    try {
      if (!/^[+-]?(?:\d+(?:\.\d*)?|\.\d+)$/.test(value))
        throw Error('Nhập một số, ví dụ 100 hoặc 0,5.');
      const tokens = tokenizeExpression(value);
      this.insert(tokens, element);
      this.constant.set('');
      this.constantError.set('');
    } catch (error) {
      this.constantError.set(error instanceof Error ? error.message : 'Số chưa hợp lệ.');
    }
  }
  private insert(inserted: readonly ExpressionToken[], element: HTMLElement): void {
    if (this.locked() || this.legacyOnly()) return;
    const tokens = [...this.tokens()];
    tokens.splice(this.cursor(), 0, ...inserted);
    if (this.changeEditor(tokens, this.cursor() + inserted.length)) element.focus();
  }
  protected moveCursor(position: number): void {
    if (!this.locked()) this.cursor.set(Math.max(0, Math.min(position, this.tokens().length)));
  }
  protected removeToken(forward = false): void {
    if (this.locked() || this.legacyOnly()) return;
    const index = forward ? this.cursor() : this.cursor() - 1;
    if (index < 0 || index >= this.tokens().length) return;
    const tokens = [...this.tokens()];
    tokens.splice(index, 1);
    this.changeEditor(tokens, forward ? this.cursor() : this.cursor() - 1);
  }
  protected editorKey(event: KeyboardEvent): void {
    if (this.locked()) return;
    if (event.key === 'ArrowLeft') this.moveCursor(this.cursor() - 1);
    else if (event.key === 'ArrowRight') this.moveCursor(this.cursor() + 1);
    else if (event.key === 'Home') this.moveCursor(0);
    else if (event.key === 'End') this.moveCursor(this.tokens().length);
    else if (event.key === 'Backspace') this.removeToken();
    else if (event.key === 'Delete') this.removeToken(true);
    else if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'z')
      event.shiftKey ? this.redo() : this.undo();
    else return;
    event.preventDefault();
  }
  protected undo(): void {
    if (this.locked() || !this.past().length) return;
    const history = this.past();
    this.future.set([...this.future(), this.snapshot()]);
    this.past.set(history.slice(0, -1));
    this.restore(history[history.length - 1]);
  }
  protected redo(): void {
    if (this.locked() || !this.future().length) return;
    const history = this.future();
    this.past.set([...this.past(), this.snapshot()]);
    this.future.set(history.slice(0, -1));
    this.restore(history[history.length - 1]);
  }
  protected requestAction(action: 'sample' | 'clear'): void {
    if (this.locked() || (action === 'sample' && !this.template())) return;
    if (this.form.controls.expression.value.trim()) this.pendingAction.set(action);
    else this.performAction(action);
  }
  protected confirmAction(): void {
    const action = this.pendingAction();
    if (action) this.performAction(action);
  }
  protected cancelAction(): void {
    if (!this.locked()) this.pendingAction.set(null);
  }
  private performAction(action: 'sample' | 'clear'): void {
    if (this.locked()) return;
    const tokens = action === 'sample' ? tokenizeExpression(this.template()!.expression) : [];
    if (this.changeEditor(tokens, tokens.length)) this.pendingAction.set(null);
  }
  private snapshot(): EditorSnapshot {
    return {
      tokens: this.tokens(),
      cursor: this.cursor(),
      expression: this.form.controls.expression.value,
      schema: this.form.controls.inputSchema.value,
      preserve: this.preserveSource(),
    };
  }
  private restore(snapshot: EditorSnapshot): void {
    if (
      snapshot.preserve &&
      this.form.controls.implementationKey.value !== this.source()?.implementationKey
    ) {
      this.updateEditor(snapshot.tokens, snapshot.cursor);
      this.pendingAction.set(null);
      return;
    }
    this.tokens.set(snapshot.tokens);
    this.cursor.set(snapshot.cursor);
    this.preserveSource.set(snapshot.preserve);
    this.form.patchValue({ expression: snapshot.expression, inputSchema: snapshot.schema });
    this.pendingAction.set(null);
    this.resetPreview();
    this.editorFeedback.set('');
  }
  private changeEditor(tokens: readonly ExpressionToken[], cursor: number): boolean {
    if (this.locked()) return false;
    try {
      const expression = tokens.map((token) => token.value).join(' ');
      tokenizeExpression(expression);
      expressionSchema(tokens);
      this.past.set([...this.past().slice(-49), this.snapshot()]);
      this.future.set([]);
      this.updateEditor(tokens, cursor);
      return true;
    } catch (error) {
      this.editorFeedback.set(
        error instanceof Error ? error.message : 'Không cập nhật được công thức.',
      );
      return false;
    }
  }
  private updateEditor(tokens: readonly ExpressionToken[], cursor: number): void {
    this.tokens.set(tokens);
    this.cursor.set(cursor);
    this.preserveSource.set(false);
    try {
      this.form.patchValue({
        expression: tokens.map((token) => token.value).join(' '),
        inputSchema: JSON.stringify(expressionSchema(tokens), null, 2),
      });
      this.editorFeedback.set('');
    } catch (error) {
      this.editorFeedback.set(
        error instanceof Error ? error.message : 'Công thức cần được ghép lại.',
      );
    }
    this.form.markAsDirty();
    this.resetPreview();
  }
  protected setSampleValue(name: string, value: string): void {
    this.sampleValues.set({ ...this.sampleValues(), [name]: value });
    this.resetPreview();
  }
  protected runPreview(): void {
    if (this.locked()) return;
    this.resetPreview();
    try {
      const parsed = this.analysis().parsed;
      if (!parsed) throw Error('Hãy hoàn chỉnh công thức trước khi tính thử.');
      const values: Record<string, number> = {};
      for (const name of parsed.variables) {
        const definition = variableDefinition(name)!,
          text = this.sampleValues()[name]?.trim().replace(',', '.') ?? '';
        const value = Number(text);
        if (
          !text ||
          !/^[+-]?(?:\d+(?:\.\d*)?|\.\d+)$/.test(text) ||
          !Number.isFinite(value) ||
          (definition.type === 'integer' && !Number.isInteger(value)) ||
          value < (definition.minimum ?? 0)
        ) {
          throw Error(
            'Nhập ' +
              definition.label.toLowerCase() +
              ' hợp lệ' +
              (definition.type === 'integer' ? ' bằng số nguyên.' : '.'),
          );
        }
        values[name] = value;
      }
      this.previewResult.set(parsed.evaluate(values));
    } catch (error) {
      this.previewError.set(error instanceof Error ? error.message : 'Không tính thử được.');
    }
  }
  private resetPreview(): void {
    this.previewResult.set(null);
    this.previewError.set('');
  }
  private locked(): boolean {
    return this.busy() || this.blocked();
  }
  protected submit(element: HTMLFormElement, editor: HTMLElement): void {
    if (this.locked() || this.pendingAction() !== null) return;
    this.submitted.set(true);
    this.form.markAllAsTouched();
    if (!this.preserveSource() && !this.analysis().parsed) {
      editor.focus();
      return;
    }
    const value = this.form.getRawValue();
    if (this.form.invalid || value.version === null) {
      element.querySelector<HTMLElement>('[aria-invalid="true"]')?.focus();
      return;
    }
    this.save.emit({
      code: value.code,
      version: value.version,
      expression: value.expression,
      implementationKey: value.implementationKey as FormulaImplementationKey,
      inputSchema: parseFormulaSchema(value.inputSchema),
      description: value.description || null,
    });
  }
  protected fieldError(
    name: 'code' | 'version' | 'implementationKey' | 'inputSchema',
  ): string | null {
    const control = this.form.controls[name];
    if (!control.touched || !control.invalid) return null;
    if (name === 'implementationKey') return 'Vui lòng chọn đại lượng cần tính.';
    if (name === 'version')
      return 'Phiên bản phải là số nguyên từ 1 đến ' + MAX_FORMULA_VERSION + '.';
    if (name === 'code') return 'Mã quản lý cần có nội dung, tối đa 100 ký tự.';
    return control.hasError('schema')
      ? String(control.getError('schema'))
      : 'Cấu trúc đầu vào chưa hợp lệ.';
  }
}
