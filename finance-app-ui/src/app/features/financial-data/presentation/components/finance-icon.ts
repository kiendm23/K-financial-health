import { Component, input } from '@angular/core';

const paths = {
  pulse: 'M3 12h4l3-7 4 14 3-7h4',
  home: 'm3 10 9-7 9 7v11h-6v-7H9v7H3z',
  data: 'M4 5h16M4 12h16M4 19h10',
  check: 'm9 11 3 3L22 4M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11',
  chart: 'M21 12a9 9 0 1 1-9-9v9z',
  history: 'M3 3v6h6M3 9a9 9 0 1 1 0 6M12 7v5l3 2',
  logout: 'M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9',
  plus: 'M12 5v14M5 12h14',
  upload: 'M12 16V4M7 9l5-5 5 5M4 20h16',
  search: 'M21 21l-5-5M18 10a8 8 0 1 1-16 0 8 8 0 0 1 16 0',
  edit: 'M4 20h4L20 8l-4-4L4 16zM14 6l4 4',
  trash: 'M4 7h16M9 7V4h6v3M6 7l1 13h10l1-13M10 11v5M14 11v5',
  info: 'M12 11v5M12 7h.01M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0',
  close: 'm6 6 12 12M6 18 18 6',
  chevron: 'm6 9 6 6 6-6',
} as const;
export type FinanceIconName = keyof typeof paths;
@Component({
  selector: 'app-finance-icon',
  template:
    '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path [attr.d]="paths[name()]" /></svg>',
  styles:
    ':host { display: inline-flex; width: 20px; height: 20px; flex-shrink: 0; } svg { width: 100%; height: 100%; }',
})
export class FinanceIcon {
  readonly name = input.required<FinanceIconName>();
  protected readonly paths = paths;
}
