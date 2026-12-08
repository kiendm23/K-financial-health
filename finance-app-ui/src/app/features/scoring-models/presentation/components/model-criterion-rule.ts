import { Component, computed, effect, input, output, untracked } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { ScoringRule } from '../../../scoring-rules/domain/models/scoring-rule';
import { ModelCriterion } from '../../domain/models/scoring-model';
import { isCriterionRuleCompatible } from '../../domain/policies/criterion-rule-compatibility';
import { ModelRulePreview } from './model-rule-preview';

@Component({
  selector: 'app-model-criterion-rule',
  imports: [ReactiveFormsModule, ModelRulePreview],
  templateUrl: './model-criterion-rule.html',
  styleUrl: './model-criterion-rule.scss',
})
export class ModelCriterionRule {
  readonly criterion = input.required<ModelCriterion>();
  readonly rules = input<readonly ScoringRule[]>([]);
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly busy = input(false);
  readonly readOnly = input(false);
  readonly save = output<number | null>();
  readonly reload = output<void>();
  protected readonly control = new FormControl<number | null>(null);
  private readonly value = toSignal(this.control.valueChanges, { initialValue: null });
  private readonly selectionKey = computed(
    () => this.criterion().id + ':' + this.criterion().scoringRuleId,
  );
  protected readonly choices = computed(() =>
    this.rules().filter((rule) => isCriterionRuleCompatible(this.criterion().criterionCode, rule)),
  );
  protected readonly selected = computed(
    () => this.rules().find((rule) => rule.id === this.value()) ?? null,
  );
  protected readonly missingCurrent = computed(() => {
    const id = this.criterion().scoringRuleId;
    return id !== null && !this.choices().some((rule) => rule.id === id);
  });
  protected readonly changed = computed(() => this.value() !== this.criterion().scoringRuleId);
  protected readonly valid = computed(
    () =>
      this.value() === null ||
      (!this.loading() && !this.error() && this.choices().some((rule) => rule.id === this.value())),
  );
  constructor() {
    effect(() => {
      this.selectionKey();
      untracked(() => this.control.reset(this.criterion().scoringRuleId));
    });
  }
  protected clear(): void {
    if (!this.busy() && !this.readOnly()) this.control.setValue(null);
  }
  protected submit(): void {
    this.control.markAsTouched();
    if (!this.busy() && !this.readOnly() && this.changed() && this.valid())
      this.save.emit(this.control.value);
  }
}
