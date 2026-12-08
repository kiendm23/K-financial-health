import { Component, effect, input, output, signal, untracked } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormArray, FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import {
  CreateScoringRuleInput,
  MAX_RULE_VERSION,
  ScoringRule,
  ScoringRuleType,
  RuleParameters,
} from '../../domain/models/scoring-rule';
import {
  decimalValidator,
  distinctInputsValidator,
  ruleCodeValidator,
  ruleVersionValidator,
  componentCodeValidator,
  ratioValidator,
  weightRowsValidator,
} from '../forms/scoring-rule.validators';
import { normalizeRuleWeights, ratioTotal } from '../../domain/validation/rule-parameters';

type PointGroup = FormGroup<{
  inputValue: FormControl<string>;
  scoreValue: FormControl<string>;
}>;
type WeightGroup = FormGroup<{ code: FormControl<string>; weight: FormControl<string> }>;

@Component({
  selector: 'app-scoring-rule-form',
  imports: [ReactiveFormsModule],
  templateUrl: './scoring-rule-form.html',
  styleUrl: './scoring-rule-form.scss',
})
export class ScoringRuleForm {
  readonly source = input<ScoringRule | null>(null);
  readonly version = input(1);
  readonly resetKey = input(0);
  readonly busy = input(false);
  readonly blocked = input(false);
  readonly error = input<string | null>(null);
  readonly save = output<CreateScoringRuleInput>();
  readonly cancel = output<void>();
  readonly edited = output<void>();
  protected readonly maximumVersion = MAX_RULE_VERSION;
  protected readonly kind = signal<ScoringRuleType>('LINEAR_INTERPOLATION');
  protected readonly weightTotal = signal<string | null>(null);
  protected readonly form = new FormGroup({
    code: new FormControl('', { nonNullable: true, validators: ruleCodeValidator }),
    version: new FormControl<number | null>(1, ruleVersionValidator),
    description: new FormControl('', { nonNullable: true }),
    ruleType: new FormControl<ScoringRuleType>('LINEAR_INTERPOLATION', { nonNullable: true }),
    indicatorCode: new FormControl('', { nonNullable: true, validators: componentCodeValidator }),
    points: new FormArray<PointGroup>([], { validators: distinctInputsValidator }),
    weights: new FormArray<WeightGroup>([], { validators: weightRowsValidator }),
  });
  protected readonly points = this.form.controls.points;
  protected readonly weights = this.form.controls.weights;

  constructor() {
    this.form.controls.ruleType.valueChanges
      .pipe(takeUntilDestroyed())
      .subscribe(() => this.activateType());
    this.form.valueChanges.pipe(takeUntilDestroyed()).subscribe(() => {
      this.edited.emit();
      this.updateTotal();
    });
    effect(() => {
      this.resetKey();
      const source = this.source(),
        version = this.version();
      untracked(() => {
        const points = source?.points.length
          ? source.points
          : [
              { inputValue: '', scoreValue: '' },
              { inputValue: '', scoreValue: '' },
            ];
        const parameters = source?.parameters;
        const weights =
          parameters && 'weights' in parameters
            ? Object.entries(parameters.weights).map(([code, weight]) => ({ code, weight }))
            : [
                { code: '', weight: '' },
                { code: '', weight: '' },
              ];
        this.points.clear({ emitEvent: false });
        for (const value of points) this.points.push(this.point(value), { emitEvent: false });
        this.weights.clear({ emitEvent: false });
        for (const value of weights)
          this.weights.push(this.weightGroup(value), { emitEvent: false });
        this.form.reset(
          {
            code: source?.code ?? '',
            version,
            description: source?.description ?? '',
            ruleType: source?.ruleType ?? 'LINEAR_INTERPOLATION',
            indicatorCode:
              parameters && 'indicatorCode' in parameters ? parameters.indicatorCode : '',
            points: points.map((p) => ({ inputValue: p.inputValue, scoreValue: p.scoreValue })),
            weights,
          },
          { emitEvent: false },
        );
        this.activateType();
      });
    });
  }
  private activateType(): void {
    const type = this.form.controls.ruleType.value;
    this.kind.set(type);
    const controls = [
      [this.points, type === 'LINEAR_INTERPOLATION'],
      [this.weights, type === 'WEIGHTED_MEAN'],
      [this.form.controls.indicatorCode, type === 'SINGLE_INDICATOR'],
    ] as const;
    for (const [control, enabled] of controls)
      if (enabled) control.enable({ emitEvent: false });
      else control.disable({ emitEvent: false });
    this.form.updateValueAndValidity({ emitEvent: false });
    this.updateTotal();
  }
  private updateTotal(): void {
    try {
      this.weightTotal.set(ratioTotal(this.weights.getRawValue().map((row) => row.weight)));
    } catch {
      this.weightTotal.set(null);
    }
  }
  private weightGroup(value = { code: '', weight: '' }): WeightGroup {
    return new FormGroup({
      code: new FormControl(value.code, { nonNullable: true, validators: componentCodeValidator }),
      weight: new FormControl(value.weight, { nonNullable: true, validators: ratioValidator }),
    });
  }
  protected addWeight(): void {
    if (!this.busy() && !this.blocked()) this.weights.push(this.weightGroup());
  }
  protected removeWeight(index: number): void {
    if (!this.busy() && !this.blocked() && this.weights.length > 2) this.weights.removeAt(index);
  }
  protected weightError(index: number, field: 'code' | 'weight'): string | null {
    const control = this.weights.at(index).controls[field];
    if (!control.touched) return null;
    const error = control.getError(field === 'code' ? 'component' : 'ratio');
    return error ? String(error) : null;
  }
  private point(value = { inputValue: '', scoreValue: '' }): PointGroup {
    return new FormGroup({
      inputValue: new FormControl(value.inputValue, {
        nonNullable: true,
        validators: decimalValidator('input'),
      }),
      scoreValue: new FormControl(value.scoreValue, {
        nonNullable: true,
        validators: decimalValidator('score'),
      }),
    });
  }
  protected addPoint(): void {
    if (!this.busy() && !this.blocked()) this.points.push(this.point());
  }
  protected removePoint(index: number): void {
    if (!this.busy() && !this.blocked() && this.points.length > 2) this.points.removeAt(index);
  }
  protected pointError(index: number, field: 'inputValue' | 'scoreValue'): string | null {
    const control = this.points.at(index).controls[field];
    return control.touched && control.hasError('decimal')
      ? String(control.getError('decimal'))
      : null;
  }
  protected submit(): void {
    if (this.busy() || this.blocked()) return;
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    if (this.form.valid && value.version !== null) {
      const type = this.kind();
      let parameters: RuleParameters = null;
      if (type === 'WEIGHTED_MEAN') parameters = { weights: normalizeRuleWeights(value.weights) };
      if (type === 'SINGLE_INDICATOR') parameters = { indicatorCode: value.indicatorCode };
      this.save.emit({
        code: value.code,
        version: value.version,
        description: value.description,
        ruleType: type,
        parameters,
        points: type === 'LINEAR_INTERPOLATION' ? value.points : [],
      });
    }
  }
}
