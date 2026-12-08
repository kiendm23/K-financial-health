import { Component, computed, effect, input, output, untracked } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Formula } from '../../../scoring-configuration/domain/models/formula';
import { Indicator } from '../../../scoring-configuration/domain/models/indicator';
import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';
import { ModelIndicator, ModelIndicatorInput } from '../../domain/models/scoring-model';
import { isFormulaCompatible } from '../../domain/policies/formula-compatibility';
import { isScoringRuleCompatible } from '../../domain/policies/scoring-rule-compatibility';
import { ModelRulePreview } from './model-rule-preview';

@Component({
  selector: 'app-model-indicator-editor',
  imports: [ReactiveFormsModule, ModelRulePreview],
  templateUrl: './model-indicator-editor.html',
  styleUrl: '../styles/model-forms.scss',
})
export class ModelIndicatorEditor {
  readonly configuration = input<ModelIndicator | null>(null);
  readonly indicators = input<readonly Indicator[]>([]);
  readonly formulas = input<readonly Formula[]>([]);
  readonly rules = input<readonly ScoringRule[]>([]);
  readonly rulesLoading = input(false);
  readonly rulesError = input<string | null>(null);
  readonly busy = input(false);
  readonly readOnly = input(false);
  readonly unavailable = input(false);
  readonly save = output<ModelIndicatorInput>();
  readonly cancel = output<void>();
  readonly retryRules = output<void>();
  protected readonly form = new FormGroup({
    indicatorId: new FormControl<number | null>(null, Validators.required),
    formulaId: new FormControl<number | null>(null, Validators.required),
    scoringRuleId: new FormControl<number | null>(null),
  });
  private readonly indicatorId = toSignal(this.form.controls.indicatorId.valueChanges, {
    initialValue: null,
  });
  private readonly formulaId = toSignal(this.form.controls.formulaId.valueChanges, {
    initialValue: null,
  });
  protected readonly scoringRuleId = toSignal(this.form.controls.scoringRuleId.valueChanges, {
    initialValue: null,
  });
  protected readonly compatibleRules = computed(() => {
    const indicator = this.indicator();
    return indicator ? this.rules().filter((rule) => isScoringRuleCompatible(indicator, rule)) : [];
  });
  protected readonly selectedRule = computed(
    () => this.rules().find((rule) => rule.id === this.scoringRuleId()) ?? null,
  );
  protected readonly currentRuleOutsideChoices = computed(() => {
    const item = this.configuration();
    return (
      item?.scoringRuleId != null &&
      !this.compatibleRules().some((rule) => rule.id === item.scoringRuleId)
    );
  });
  protected readonly validRule = computed(() => {
    const id = this.scoringRuleId();
    return (
      id === null ||
      id === this.configuration()?.scoringRuleId ||
      (!this.rulesLoading() &&
        !this.rulesError() &&
        this.compatibleRules().some((rule) => rule.id === id))
    );
  });
  protected readonly changed = computed(() => {
    const item = this.configuration();
    return (
      !item || this.formulaId() !== item.formulaId || this.scoringRuleId() !== item.scoringRuleId
    );
  });
  protected readonly indicator = computed(() => {
    const existing = this.configuration();
    return existing
      ? {
          code: existing.indicatorCode,
          unit: existing.unit,
          valueType: existing.valueType,
        }
      : (this.indicators().find((i) => i.id === this.indicatorId()) ?? null);
  });
  protected readonly compatible = computed(() => {
    const indicator = this.indicator();
    return indicator ? this.formulas().filter((f) => isFormulaCompatible(indicator, f)) : [];
  });
  protected readonly currentOutsideChoices = computed(() => {
    const existing = this.configuration();
    return existing && !this.compatible().some((f) => f.id === existing.formulaId);
  });
  protected readonly validFormula = computed(() =>
    this.compatible().some((f) => f.id === this.formulaId()),
  );
  protected readonly preview = computed(() => {
    const id = this.formulaId(),
      existing = this.configuration();
    const formula = this.formulas().find((f) => f.id === id);
    if (formula) return formula;
    return existing && id === existing.formulaId
      ? {
          expression: existing.formulaExpression,
          implementationKey: existing.formulaImplementationKey,
          description: null,
        }
      : null;
  });
  constructor() {
    effect(() => {
      const item = this.configuration();
      untracked(() =>
        this.form.reset({
          indicatorId: item?.indicatorId ?? null,
          formulaId: item?.formulaId ?? null,
          scoringRuleId: item?.scoringRuleId ?? null,
        }),
      );
    });
  }
  protected changeIndicator(): void {
    this.form.controls.formulaId.reset(null);
    this.form.controls.scoringRuleId.reset(null);
  }
  protected clearRule(): void {
    if (this.busy() || this.readOnly() || this.unavailable()) return;
    this.form.controls.scoringRuleId.setValue(null);
    this.form.controls.scoringRuleId.markAsDirty();
  }
  protected submit(): void {
    if (this.busy() || this.readOnly() || this.unavailable()) return;
    this.form.markAllAsTouched();
    const value = this.form.getRawValue();
    if (
      value.indicatorId &&
      value.formulaId &&
      this.validRule() &&
      this.changed() &&
      this.compatible().some((f) => f.id === value.formulaId)
    ) {
      this.save.emit({
        indicatorId: value.indicatorId,
        formulaId: value.formulaId,
        scoringRuleId: value.scoringRuleId,
      });
    }
  }
}
