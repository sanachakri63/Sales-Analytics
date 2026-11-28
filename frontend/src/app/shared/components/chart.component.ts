import {
  AfterViewInit,
  Component,
  ElementRef,
  Input,
  OnChanges,
  OnDestroy,
  ViewChild,
} from '@angular/core';
import { Chart, ChartConfiguration, registerables } from 'chart.js';

Chart.register(...registerables);
Chart.defaults.font.family = 'system-ui, -apple-system, "Segoe UI", sans-serif';
Chart.defaults.font.size = 12;

/**
 * Reusable wrapper around Chart.js.
 * Usage: <app-chart [config]="myConfig" [height]="300" />
 * When `config` changes (new data from the API) the chart is redrawn.
 */
@Component({
  selector: 'app-chart',
  template: `<div class="chart-box" [style.height.px]="height"><canvas #canvas [attr.aria-label]="ariaLabel" role="img"></canvas></div>`,
  styles: `.chart-box { position: relative; width: 100%; }`,
})
export class ChartComponent implements AfterViewInit, OnChanges, OnDestroy {
  @Input({ required: true }) config!: ChartConfiguration;
  @Input() height = 300;
  @Input() ariaLabel = 'Chart';

  @ViewChild('canvas', { static: true }) canvas!: ElementRef<HTMLCanvasElement>;
  private chart?: Chart;
  private frame = 0;
  private viewReady = false;

  ngAfterViewInit(): void {
    this.viewReady = true;
    this.scheduleRender();
  }

  ngOnChanges(): void {
    if (this.viewReady) this.scheduleRender();
  }

  ngOnDestroy(): void {
    cancelAnimationFrame(this.frame);
    this.chart?.destroy();
  }

  /**
   * Draw on the next animation frame: by then the surrounding card is visible
   * and Chart.js can measure the real width of the container.
   */
  private scheduleRender(): void {
    cancelAnimationFrame(this.frame);
    this.frame = requestAnimationFrame(() => {
      this.chart?.destroy();
      this.chart = new Chart(this.canvas.nativeElement, this.config);
    });
  }
}
