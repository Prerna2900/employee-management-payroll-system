import {
  AfterViewInit,
  Component,
  ElementRef,
  OnDestroy,
  ViewChild,
  effect,
  input
} from '@angular/core';
import {
  ArcElement,
  BarController,
  BarElement,
  CategoryScale,
  Chart,
  ChartConfiguration,
  ChartType,
  DoughnutController,
  Filler,
  Legend,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip
} from 'chart.js';

Chart.register(
  ArcElement,
  BarController,
  BarElement,
  CategoryScale,
  DoughnutController,
  Filler,
  Legend,
  LineController,
  LineElement,
  LinearScale,
  PointElement,
  Tooltip
);

export interface ChartDataset {
  label: string;
  data: number[];
  color: string;
  fill?: boolean;
  dashed?: boolean;
  hidden?: boolean;
}

@Component({
  selector: 'app-chart',
  standalone: true,
  template: '<div class="chart-host"><canvas #canvas></canvas></div>',
  styles: [`
    .chart-host {
      position: relative;
      width: 100%;
      height: 100%;
      min-height: 220px;
    }
  `]
})
export class ChartComponent implements AfterViewInit, OnDestroy {
  @ViewChild('canvas', { static: true }) canvas!: ElementRef<HTMLCanvasElement>;

  readonly type = input<ChartType>('line');
  readonly labels = input<string[]>([]);
  readonly datasets = input<ChartDataset[]>([]);
  readonly legend = input<boolean>(false);
  readonly currency = input<string>('₹');
  readonly showGrid = input<boolean>(true);
  readonly aspectRatio = input<number>(2.4);

  private chart?: Chart;

  constructor() {
    effect(() => {
      // Track inputs so the chart re-renders when data changes.
      const type = this.type();
      const labels = this.labels();
      const datasets = this.datasets();
      if (this.chart) {
        this.chart.destroy();
        this.chart = undefined;
      }
      if (this.canvas) {
        this.build(type, labels, datasets);
      }
    });
  }

  ngAfterViewInit(): void {
    this.build(this.type(), this.labels(), this.datasets());
  }

  ngOnDestroy(): void {
    this.chart?.destroy();
  }

  private build(type: ChartType, labels: string[], datasets: ChartDataset[]): void {
    if (!this.canvas || !datasets.length) {
      return;
    }
    this.chart?.destroy();
    this.chart = undefined;
    const ctx = this.canvas.nativeElement.getContext('2d');
    if (!ctx) {
      return;
    }

    const config: ChartConfiguration = {
      type,
      data: {
        labels,
        datasets: datasets.map(dataset => {
          if (type === 'doughnut' || type === 'pie') {
            return {
              label: dataset.label,
              data: dataset.data,
              backgroundColor: this.palette(dataset.color, dataset.data.length),
              borderWidth: 2,
              borderColor: '#ffffff'
            };
          }
          return {
            label: dataset.label,
            data: dataset.data,
            borderColor: dataset.color,
            backgroundColor: this.alpha(dataset.color, 0.12),
            fill: dataset.fill ?? false,
            tension: 0.4,
            borderWidth: 2.4,
            borderDash: dataset.dashed ? [6, 5] : undefined,
            pointRadius: 0,
            pointHoverRadius: 5,
            pointBackgroundColor: dataset.color,
            pointBorderColor: '#fff',
            pointBorderWidth: 2
          };
        })
      },
      options: this.options(type)
    };

    this.chart = new Chart(ctx, config);
  }

  private options(type: ChartType): ChartConfiguration['options'] {
    const horizontal = type === 'line' || type === 'bar';
    const currency = this.currency();
    return {
      responsive: true,
      maintainAspectRatio: false,
      interaction: { mode: 'index', intersect: false },
      plugins: {
        legend: {
          display: this.legend(),
          position: 'bottom',
          labels: {
            usePointStyle: true,
            pointStyle: 'circle',
            boxWidth: 8,
            boxHeight: 8,
            padding: 18,
            color: '#64748b',
            font: { family: 'Inter', size: 11, weight: 500 }
          }
        },
        tooltip: {
          backgroundColor: '#0b1220',
          padding: 11,
          titleFont: { family: 'Inter', size: 12, weight: 700 },
          bodyFont: { family: 'Inter', size: 12 },
          cornerRadius: 9,
          displayColors: true,
          boxWidth: 7,
          boxHeight: 7,
          usePointStyle: true,
          callbacks: {
            label: item => `${item.dataset.label}: ${currency}${Number(item.parsed.y ?? item.parsed).toLocaleString('en-IN')}`
          }
        }
      },
      scales: horizontal
        ? {
            x: {
              grid: { display: false },
              border: { display: false },
              ticks: { color: '#94a3b8', font: { family: 'Inter', size: 11 } }
            },
            y: {
              grid: { display: this.showGrid(), color: '#f1f4f9' },
              border: { display: false },
              ticks: {
                color: '#94a3b8',
                font: { family: 'Inter', size: 11 },
                callback: value => this.compact(Number(value))
              }
            }
          }
        : {}
    };
  }

  private compact(value: number): string {
    if (Math.abs(value) >= 100000) {
      return `${(value / 100000).toFixed(1)}L`;
    }
    if (Math.abs(value) >= 1000) {
      return `${(value / 1000).toFixed(0)}K`;
    }
    return `${value}`;
  }

  private palette(base: string, count: number): string[] {
    const preset: Record<string, string[]> = {
      '#7c3aed': ['#7c3aed', '#a78bfa', '#c4b5fd', '#ddd6fe', '#ede9fe', '#f5f3ff'],
      '#2563eb': ['#2563eb', '#60a5fa', '#93c5fd', '#bfdbfe', '#dbeafe', '#eff6ff']
    };
    if (preset[base] && count <= preset[base].length) {
      return preset[base].slice(0, count);
    }
    const multi = ['#7c3aed', '#2563eb', '#0d9488', '#d97706', '#db2777', '#4f46e5', '#0891b2', '#65a30d'];
    return Array.from({ length: count }, (_, index) => multi[index % multi.length]);
  }

  private alpha(hex: string, alpha: number): string {
    const value = hex.replace('#', '');
    const r = parseInt(value.substring(0, 2), 16);
    const g = parseInt(value.substring(2, 4), 16);
    const b = parseInt(value.substring(4, 6), 16);
    return `rgba(${r}, ${g}, ${b}, ${alpha})`;
  }
}
