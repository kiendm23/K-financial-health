import { Component, input } from '@angular/core';
import { AssessmentGrade } from '../../domain/assessment';

@Component({
  selector: 'app-assessment-grade-badge',
  template: `
    @if (grade(); as ranking) {
      <span class="grade" [attr.data-grade]="ranking.code">{{ ranking.label }}</span>
    }
  `,
  styles: `
    .grade {
      display: inline-block;
      padding: 4px 10px;
      border-radius: 20px;
      background: #eef1f5;
      color: #3c4c61;
      font-size: 12px;
      font-weight: 600;
      line-height: 1.5;
    }
    .grade[data-grade='PRIORITY_IMPROVEMENT'] { background: #fff0ee; color: #922b23; }
    .grade[data-grade='NEEDS_IMPROVEMENT'] { background: #fff2dd; color: #825014; }
    .grade[data-grade='GOOD'] { background: #e5f4f1; color: #0f615a; }
    .grade[data-grade='VERY_GOOD'] { background: #d1f3e1; color: #15533e; }
  `,
})
export class AssessmentGradeBadge {
  readonly grade = input.required<AssessmentGrade | null>();
}
