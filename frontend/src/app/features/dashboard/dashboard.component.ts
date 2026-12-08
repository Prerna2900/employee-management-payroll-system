import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { DashboardSummary } from '../../core/models/payroll.models';
import { DashboardService, SettingsService } from '../../core/services/settings.service';
import { apiErrorMessage, currentMonthName } from '../../core/utils/format';
import { AvatarBgPipe, AvatarFgPipe, InitialsPipe } from '../../core/pipes/avatar.pipe';
import { CompactMoneyPipe } from '../../core/pipes/compact-money.pipe';
import { MoneyPipe } from '../../core/pipes/money.pipe';
import { StatCardComponent } from '../../shared/components/stat-card/stat-card.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ChartComponent, ChartDataset } from '../../shared/components/chart/chart.component';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [
    RouterLink,
    StatCardComponent,
    EmptyStateComponent,
    ChartComponent,
    MoneyPipe,
    CompactMoneyPipe,
    InitialsPipe,
    AvatarBgPipe,
    AvatarFgPipe
  ],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss'
})
export class DashboardComponent implements OnInit {
  private readonly dashboardService = inject(DashboardService);
  readonly settingsService = inject(SettingsService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly monthName = currentMonthName();

  readonly greeting = computed(() => {
    const hour = new Date().getHours();
    if (hour < 12) {
      return 'Good morning';
    }
    if (hour < 17) {
      return 'Good afternoon';
    }
    return 'Good evening';
  });

  readonly chartLabels = computed(() => this.summary()?.monthlyExpenses.map(point => point.label) ?? []);

  readonly chartDatasets = computed<ChartDataset[]>(() => {
    const points = this.summary()?.monthlyExpenses ?? [];
    return [
      {
        label: 'Net payroll',
        data: points.map(point => point.net),
        color: '#7c3aed',
        fill: true
      },
      {
        label: 'Gross payroll',
        data: points.map(point => point.gross),
        color: '#2563eb',
        dashed: true
      }
    ];
  });

  readonly maxDepartmentCount = computed(() =>
    Math.max(1, ...(this.summary()?.departmentDistribution.map(item => item.employeeCount) ?? [1]))
  );

  readonly currencySymbol = computed(() => this.settingsService.settings()?.currencySymbol ?? '₹');

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.dashboardService.summary().subscribe({
      next: summary => {
        this.summary.set(summary);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Unable to load the dashboard right now.'));
        this.loading.set(false);
      }
    });
  }

  departmentPercent(count: number): number {
    return Math.round((count / this.maxDepartmentCount()) * 100);
  }
}
