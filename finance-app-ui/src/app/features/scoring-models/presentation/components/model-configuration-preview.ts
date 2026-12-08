import { Component, input } from '@angular/core';
import { ValidatedConfiguration } from '../../domain/models/model-validation';
import { versionStatusLabel } from '../state/version-status-label';
import { ModelRulePreview } from './model-rule-preview';

@Component({
  selector: 'app-model-configuration-preview',
  imports: [ModelRulePreview],
  templateUrl: './model-configuration-preview.html',
  styleUrl: './model-configuration-preview.scss',
})
export class ModelConfigurationPreview {
  readonly configuration = input.required<ValidatedConfiguration>();
  protected readonly statusLabel = versionStatusLabel;
}
