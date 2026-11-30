import { Component, input, output } from '@angular/core';
import { Criterion } from '../../../domain/models/criterion';

@Component({
  selector: 'app-criterion-selector',
  templateUrl: './criterion-selector.html',
  styleUrl: './criterion-selector.scss',
})
export class CriterionSelector {
  readonly criteria = input.required<readonly Criterion[]>();
  readonly activeId = input<number | null>(null);
  readonly busy = input(false);
  readonly selectCriterion = output<number>();
}
