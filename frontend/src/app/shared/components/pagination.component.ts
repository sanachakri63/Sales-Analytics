import { Component, computed, input, output } from '@angular/core';
import { formatInteger } from '../format';

/**
 * Pagination bar: "Showing 11–20 of 9,994", page-size dropdown, page buttons.
 * It does not load anything itself: it tells the parent page which page / size
 * the user picked, and the parent sends a new request to the backend.
 */
@Component({
  selector: 'app-pagination',
  template: `
    <div class="pagination-bar">
      <div class="text-secondary small">
        @if (totalElements() > 0) {
          Showing <strong>{{ from() }}–{{ to() }}</strong> of <strong>{{ total() }}</strong>
        } @else {
          No rows
        }
      </div>

      <div class="d-flex align-items-center gap-2">
        <label class="small text-secondary text-nowrap" for="page-size">Rows per page</label>
        <select id="page-size" class="form-select form-select-sm w-auto"
                (change)="sizeChange.emit(+$any($event.target).value)">
          @for (s of pageSizes; track s) {
            <option [value]="s" [selected]="s === size()">{{ s }}</option>
          }
        </select>
      </div>

      <nav aria-label="Table pages">
        <ul class="pagination pagination-sm mb-0">
          <li class="page-item" [class.disabled]="page() === 0">
            <button class="page-link" (click)="go(0)" aria-label="First page"><i class="bi bi-chevron-double-left"></i></button>
          </li>
          <li class="page-item" [class.disabled]="page() === 0">
            <button class="page-link" (click)="go(page() - 1)" aria-label="Previous page"><i class="bi bi-chevron-left"></i></button>
          </li>
          @for (p of pages(); track p) {
            <li class="page-item" [class.active]="p === page()">
              <button class="page-link" (click)="go(p)">{{ p + 1 }}</button>
            </li>
          }
          <li class="page-item" [class.disabled]="page() >= totalPages() - 1">
            <button class="page-link" (click)="go(page() + 1)" aria-label="Next page"><i class="bi bi-chevron-right"></i></button>
          </li>
          <li class="page-item" [class.disabled]="page() >= totalPages() - 1">
            <button class="page-link" (click)="go(totalPages() - 1)" aria-label="Last page"><i class="bi bi-chevron-double-right"></i></button>
          </li>
        </ul>
      </nav>
    </div>
  `,
})
export class PaginationComponent {
  page = input(0);
  size = input(10);
  totalElements = input(0);
  totalPages = input(0);

  pageChange = output<number>();
  sizeChange = output<number>();

  readonly pageSizes = [5, 10, 20, 50, 100];

  from = computed(() => this.page() * this.size() + 1);
  to = computed(() => Math.min((this.page() + 1) * this.size(), this.totalElements()));
  total = computed(() => formatInteger(this.totalElements()));

  /** At most 5 page buttons around the current page. */
  pages = computed(() => {
    const start = Math.max(0, Math.min(this.page() - 2, this.totalPages() - 5));
    const end = Math.min(this.totalPages(), start + 5);
    return Array.from({ length: end - start }, (_, i) => start + i);
  });

  go(p: number): void {
    if (p < 0 || p >= this.totalPages() || p === this.page()) return;
    this.pageChange.emit(p);
  }
}
