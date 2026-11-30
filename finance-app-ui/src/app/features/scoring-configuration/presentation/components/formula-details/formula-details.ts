import { JsonPipe } from '@angular/common';
import { Component, input, output } from '@angular/core';
import { Formula } from '../../../domain/models/formula';
import { formulaImplementationLabel } from '../../forms/formula.options';

@Component({
  selector: 'app-formula-details',
  imports: [JsonPipe],
  templateUrl: './formula-details.html',
  styleUrl: './formula-details.scss',
})
export class FormulaDetails {
  readonly formula = input<Formula | null>(null);
  readonly loading = input(false);
  readonly error = input<string | null>(null);
  readonly copyEnabled = input(true);
  readonly retry = output<void>();
  readonly copyVersion = output<void>();
  protected readonly implementationLabel = formulaImplementationLabel;
}
