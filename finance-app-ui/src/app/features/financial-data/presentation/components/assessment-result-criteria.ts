import { Component, input } from '@angular/core';
import { AssessmentScoringResult } from '../../domain/assessment';
import { resultNumber } from './assessment-result-format';

@Component({
  selector: 'app-assessment-result-criteria',
  templateUrl: './assessment-result-criteria.html',
  styleUrl: './assessment-result-criteria.scss',
})
export class AssessmentResultCriteria {
  readonly result = input.required<AssessmentScoringResult>();
  readonly number = resultNumber;
}
