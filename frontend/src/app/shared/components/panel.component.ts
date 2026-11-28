import { Component, Input } from '@angular/core';

/**
 * A white card with a title that shows exactly one of:
 *   a loading spinner | an error message | an empty-state message | its content.
 * Usage:
 *   <app-panel title="Monthly Sales" [loading]="s().loading" [error]="s().error" [empty]="!s().data?.length">
 *     ...chart or table...
 *   </app-panel>
 */
@Component({
  selector: 'app-panel',
  template: `
    <section class="panel h-100">
      <header class="panel-header">
        <div>
          <h2 class="panel-title">{{ title }}</h2>
          @if (subtitle) {
            <p class="panel-subtitle">{{ subtitle }}</p>
          }
        </div>
        <div class="panel-actions"><ng-content select="[panel-actions]" /></div>
      </header>

      @if (loading) {
        <div class="state-box" role="status">
          <div class="spinner-border spinner-border-sm text-primary" aria-hidden="true"></div>
          <span>Loading from MySQL…</span>
        </div>
      } @else if (error) {
        <div class="alert alert-danger d-flex gap-2 align-items-start mb-0" role="alert">
          <i class="bi bi-exclamation-triangle-fill"></i>
          <span>{{ error }}</span>
        </div>
      } @else if (empty) {
        <div class="state-box text-secondary">
          <i class="bi bi-inbox fs-4"></i>
          <span>{{ emptyMessage }}</span>
        </div>
      }
      <div [hidden]="loading || !!error || empty">
        <ng-content />
      </div>
    </section>
  `,
})
export class PanelComponent {
  @Input({ required: true }) title!: string;
  @Input() subtitle = '';
  @Input() loading = false;
  @Input() error: string | null = null;
  @Input() empty = false;
  @Input() emptyMessage = 'No data matches the current filters.';
}
