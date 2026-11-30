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
import { FORMULA_IMPLEMENTATIONS } from '../../forms/formula.options';
import {
  formulaImplementation,
  formulaSchema,
  formulaText,
  formulaVersion,
  parseFormulaSchema,
} from '../../forms/formula.validators';

@Component({
  selector: 'app-formula-form',
  imports: [ReactiveFormsModule],
  templateUrl: './formula-form.html',
  styleUrl: './formula-form.scss',
})
export class FormulaForm {
  private readonly builder = inject(FormBuilder).nonNullable;
  readonly source = input<Formula | null>(null);
  readonly version = input(1);
  readonly resetKey = input(0);
  readonly busy = input(false);
  readonly blocked = input(false);
  readonly error = input<string | null>(null);
  readonly save = output<CreateFormulaInput>();
  readonly cancel = output<void>();
  readonly edited = output<void>();
  protected readonly implementations = FORMULA_IMPLEMENTATIONS;
  protected readonly maximumVersion = MAX_FORMULA_VERSION;
  protected readonly schemaFeedback = signal<string | null>(null);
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
    inputSchema: ['{\n  "type": "object",\n  "properties": {}\n}', formulaSchema],
    description: [''],
  });
  private readonly schemaText = toSignal(this.form.controls.inputSchema.valueChanges, {
    initialValue: this.form.controls.inputSchema.value,
  });
  protected readonly variables = computed(() => {
    try {
      return Object.keys(parseFormulaSchema(this.schemaText())['properties'] as object);
    } catch {
      return [];
    }
  });

  constructor() {
    effect(() => {
      const source = this.source(),
        version = this.version();
      this.resetKey();
      untracked(() => {
        this.schemaFeedback.set(null);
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
    this.form.controls.inputSchema.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.schemaFeedback.set(null));
  }

  protected submit(element: HTMLFormElement): void {
    if (this.busy() || this.blocked()) return;
    this.form.markAllAsTouched();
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

  protected formatSchema(format: boolean): void {
    if (this.busy() || this.blocked()) return;
    const control = this.form.controls.inputSchema;
    control.markAsTouched();
    if (control.invalid) {
      this.schemaFeedback.set(null);
      return;
    }
    if (format) control.setValue(JSON.stringify(parseFormulaSchema(control.value), null, 2));
    this.schemaFeedback.set('JSON đáp ứng cấu trúc đầu vào yêu cầu.');
  }

  protected insertVariable(name: string, element: HTMLTextAreaElement): void {
    if (this.busy() || this.blocked()) return;
    const value = this.form.controls.expression.value;
    const start = element.selectionStart ?? value.length,
      end = element.selectionEnd ?? start;
    this.form.controls.expression.setValue(value.slice(0, start) + name + value.slice(end));
    element.focus();
    element.setSelectionRange(start + name.length, start + name.length);
  }

  protected fieldError(
    name: 'code' | 'version' | 'implementationKey' | 'expression' | 'inputSchema',
  ): string | null {
    const control = this.form.controls[name];
    if (!control.touched) return null;
    if (control.hasError('required')) {
      const labels = {
        code: 'mã công thức',
        version: 'phiên bản',
        implementationKey: 'bộ xử lý',
        expression: 'biểu thức',
        inputSchema: 'cấu trúc đầu vào',
      };
      return 'Vui lòng ' + (name === 'implementationKey' ? 'chọn ' : 'nhập ') + labels[name] + '.';
    }
    if (name === 'version' && control.invalid)
      return 'Phiên bản phải là số nguyên từ 1 đến ' + MAX_FORMULA_VERSION + '.';
    if (control.hasError('codePointMax')) return 'Mã công thức tối đa 100 ký tự.';
    if (control.hasError('implementation')) return 'Vui lòng chọn bộ xử lý được hỗ trợ.';
    if (control.hasError('schema')) return String(control.getError('schema'));
    return null;
  }
}
