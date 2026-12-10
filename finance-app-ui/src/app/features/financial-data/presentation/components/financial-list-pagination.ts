import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-financial-list-pagination',
  template: `<div class="pagination">
    <span>{{ total() }} bản ghi · Trang {{ page() + 1 }}/{{ pages() }}</span>
    <div>
      <button
        class="button"
        type="button"
        [disabled]="page() === 0 || disabled()"
        (click)="changed.emit(page() - 1)"
      >
        Trước</button
      ><button
        class="button"
        type="button"
        [disabled]="page() + 1 >= pages() || disabled()"
        (click)="changed.emit(page() + 1)"
      >
        Sau
      </button>
    </div>
  </div>`,
  styleUrls: ['../styles/_finance-controls.scss'],
  styles: `
    .pagination {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 12px;
      padding: 14px 20px;
      border-top: 1px solid #eef1f4;
      color: #5b6676;
      font-size: 13px;
    }
    .pagination div {
      display: flex;
      gap: 8px;
    }
    .pagination .button {
      min-height: 36px;
    }
  `,
})
export class FinancialListPagination {
  readonly total = input(0);
  readonly page = input(0);
  readonly pages = input(0);
  readonly disabled = input(false);
  readonly changed = output<number>();
}
