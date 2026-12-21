import { Component, computed, input } from '@angular/core';
import { RouterLink } from '@angular/router';
import { AssessmentInputs } from '../../domain/assessment';
import { dateLabel } from '../../domain/financial-entry';
import { overviewChecks } from '../../domain/overview';

@Component({
  selector: 'app-overview-readiness-card',
  imports: [RouterLink],
  templateUrl: './overview-readiness-card.html',
  styleUrl: './overview-readiness-card.scss',
})
export class OverviewReadinessCard {
  readonly inputs = input<AssessmentInputs | null>(null);
  readonly loading = input(false);
  readonly error = input('');
  readonly date = dateLabel;
  readonly checks = computed(() => this.inputs() ? overviewChecks(this.inputs()!) : []);
  readonly ready = computed(() => this.checks().filter(row => row.ready).length);
}
