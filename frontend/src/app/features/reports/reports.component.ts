import { Component, OnInit, computed, inject, signal } from '@angular/core';
import {
  AnnualExpenseReport,
  DepartmentStat,
  MonthlyExpensePoint,
  Payroll,
  SalarySummaryRow
} from '../../core/models/payroll.models';
import { ReportService } from '../../core/services/payroll.service';
import { SettingsService } from '../../core/services/settings.service';
import { ToastService } from '../../core/services/toast.service';
import {
  MONTHS,
  apiErrorMessage,
  downloadBlob,
  previousYears
} from '../../core/utils/format';
import { MoneyPipe } from '../../core/pipes/money.pipe';
import { CompactMoneyPipe } from '../../core/pipes/compact-money.pipe';
import { AvatarBgPipe, AvatarFgPipe, InitialsPipe } from '../../core/pipes/avatar.pipe';
import { ChartComponent, ChartDataset } from '../../shared/components/chart/chart.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';

type ReportTab = 'expenses' | 'salaries' | 'pending';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [
    MoneyPipe,
    CompactMoneyPipe,
    InitialsPipe,
    AvatarBgPipe,
    AvatarFgPipe,
    ChartComponent,
    EmptyStateComponent
  ],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.scss'
})
export class ReportsComponent implements OnInit {
  private readonly reportService = inject(ReportService);
  private readonly settingsService = inject(SettingsService);
  private readonly toast = inject(ToastService);

  readonly annual = signal<AnnualExpenseReport | null>(null);
  readonly departments = signal<DepartmentStat[]>([]);
  readonly salaryRows = signal<SalarySummaryRow[]>([]);
  readonly pending = signal<Payroll[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly tab = signal<ReportTab>('expenses');
  readonly year = signal(new Date().getFullYear());
  readonly years = previousYears(5);

  readonly currencySymbol = computed(() => this.settingsService.settings()?.currencySymbol ?? '₹');

  readonly monthLabels = computed(() => this.annual()?.months.map(point => point.label) ?? []);

  readonly expenseDatasets = computed<ChartDataset[]>(() => {
    const points = this.annual()?.months ?? [];
    return [
      { label: 'Gross', data: points.map(point => point.gross), color: '#2563eb', fill: false },
      { label: 'Net', data: points.map(point => point.net), color: '#7c3aed', fill: true }
    ];
  });

  readonly departmentLabels = computed(() => this.departments().map(dept => dept.name));

  readonly departmentDatasets = computed<ChartDataset[]>(() => [{
    label: 'Employees',
    data: this.departments().map(dept => dept.employeeCount),
    color: '#7c3aed'
  }]);

  readonly avgNet = computed(() => {
    const annual = this.annual();
    if (!annual || !annual.payrollCount) {
      return 0;
    }
    return annual.totalNet / annual.payrollCount;
  });

  readonly highestMonth = computed<MonthlyExpensePoint | null>(() => {
    const months = this.annual()?.months ?? [];
    if (!months.length) {
      return null;
    }
    return months.reduce((best, point) => (point.net > best.net ? point : best));
  });

  readonly salaryTotals = computed(() =>
    this.salaryRows().reduce(
      (totals, row) => ({
        basic: totals.basic + row.basicSalary,
        allowances: totals.allowances + row.allowances,
        bonuses: totals.bonuses + row.bonuses,
        deductions: totals.deductions + row.deductions,
        gross: totals.gross + row.grossSalary,
        net: totals.net + row.netSalary
      }),
      { basic: 0, allowances: 0, bonuses: 0, deductions: 0, gross: 0, net: 0 }
    ));

  ngOnInit(): void {
    this.loadAll();
  }

  loadAll(): void {
    this.loading.set(true);
    this.error.set('');
    let pending = 3;
    const done = () => {
      pending -= 1;
      if (pending === 0) {
        this.loading.set(false);
      }
    };

    this.reportService.monthlyExpenses(this.year()).subscribe({
      next: annual => { this.annual.set(annual); done(); },
      error: error => { this.error.set(apiErrorMessage(error, 'Unable to load reports.')); done(); }
    });
    this.reportService.departmentDistribution().subscribe({
      next: list => { this.departments.set(list); done(); },
      error: () => done()
    });
    this.reportService.salarySummary().subscribe({
      next: rows => { this.salaryRows.set(rows); done(); },
      error: () => done()
    });
    this.reportService.pendingPayments().subscribe({
      next: list => this.pending.set(list),
      error: () => undefined
    });
  }

  loadYear(year: number): void {
    this.year.set(year);
    this.reportService.monthlyExpenses(year).subscribe({
      next: annual => this.annual.set(annual),
      error: error => this.toast.error('Could not load year', apiErrorMessage(error))
    });
  }

  setTab(tab: ReportTab): void {
    this.tab.set(tab);
  }

  monthLabel(month: number): string {
    return MONTHS[month - 1] ?? '';
  }

  exportExpenses(): void {
    const annual = this.annual();
    if (!annual) {
      return;
    }
    const rows = [
      ['Month', 'Gross', 'Net', 'Payslips'],
      ...annual.months.map(point => [point.label, point.gross, point.net, point.payrollCount])
    ];
    this.downloadCsv(`payroll-expenses-${annual.year}.csv`, rows);
  }

  exportSalaries(): void {
    const rows = [
      ['Code', 'Employee', 'Department', 'Designation', 'Basic', 'Allowances', 'Bonuses', 'Deductions', 'Gross', 'Net'],
      ...this.salaryRows().map(row => [
        row.employeeCode,
        row.employeeName,
        row.departmentName,
        row.designation,
        row.basicSalary,
        row.allowances,
        row.bonuses,
        row.deductions,
        row.grossSalary,
        row.netSalary
      ])
    ];
    this.downloadCsv('salary-structure.csv', rows);
  }

  exportPending(): void {
    const rows = [
      ['Code', 'Employee', 'Department', 'Period', 'Net pay', 'Status'],
      ...this.pending().map(row => [
        row.employeeCode,
        row.employeeName,
        row.departmentName,
        row.monthLabel,
        row.netSalary,
        row.paymentStatus
      ])
    ];
    this.downloadCsv('pending-payments.csv', rows);
  }

  percent(count: number): number {
    const total = this.departments().reduce((sum, dept) => sum + dept.employeeCount, 0) || 1;
    return Math.round((count / total) * 100);
  }

  private downloadCsv(filename: string, rows: (string | number)[][]): void {
    const csv = rows
      .map(row => row.map(cell => `"${String(cell).replace(/"/g, '""')}"`).join(','))
      .join('\r\n');
    const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8;' });
    downloadBlob(blob, filename);
    this.toast.success('Export ready', filename);
  }
}
