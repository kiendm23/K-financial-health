import { Component, input, output } from '@angular/core';
import { ActivationStatus } from '../../../domain/models/criterion';

@Component({
  selector: 'app-criteria-status-filter',
  templateUrl: './criteria-status-filter.html',
  styleUrl: './criteria-status-filter.scss',
})
export class CriteriaStatusFilter {
  readonly value = input<ActivationStatus | null>(null);
  readonly invalid = input(false);
  readonly disabled = input(false);
  readonly statusChange = output<ActivationStatus | null>();

  protected change(event: Event): void {
    const value = (event.target as HTMLSelectElement).value;
    if (value === '' || value === 'ACTIVE' || value === 'INACTIVE') {
      this.statusChange.emit(value === '' ? null : value);
    }
  }
}
