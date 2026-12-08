import { Component, computed, input, output } from '@angular/core';
import {
  ModelConfigurationIssue,
  ModelValidationReport,
} from '../../domain/models/model-validation';
import { ModelCriterion } from '../../domain/models/scoring-model';
import { modelValidationTarget } from '../state/model-validation-target';
import { ModelConfigurationPreview } from './model-configuration-preview';

@Component({
  selector: 'app-model-validation-panel',
  imports: [ModelConfigurationPreview],
  templateUrl: './model-validation-panel.html',
  styleUrl: './model-validation-panel.scss',
})
export class ModelValidationPanel {
  readonly report = input<ModelValidationReport | null>(null);
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly disabled = input(false);
  readonly editable = input(false);
  readonly navigable = input(true);
  readonly criteria = input<readonly ModelCriterion[]>([]);
  readonly retry = output<void>();
  readonly locate = output<ModelConfigurationIssue>();
  protected readonly rows = computed(() =>
    (this.report()?.errors ?? []).map((issue) => {
      const target = modelValidationTarget(issue, this.criteria());
      const canLocate =
        this.navigable() &&
        target &&
        (this.editable() || !['addCriterion', 'addIndicator'].includes(target.kind));
      const label =
        target?.kind === 'addCriterion'
          ? 'Thêm tiêu chí'
          : target?.kind === 'addIndicator'
            ? 'Thêm đặc trưng'
            : 'Xem vị trí';
      return { issue, canLocate: !!canLocate, label };
    }),
  );
  protected value(value: unknown): string {
    if (value === null || value === undefined) return 'Chưa có giá trị';
    if (typeof value === 'string') return value;
    if (typeof value === 'object') return JSON.stringify(value, null, 2);
    return String(value);
  }
}
