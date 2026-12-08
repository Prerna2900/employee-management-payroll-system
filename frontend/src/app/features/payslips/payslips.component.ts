import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { Employee, Page, Payroll, Payslip } from '../../core/models/payroll.models';
import { EmployeeService } from '../../core/services/employee.service';
import { PayrollService } from '../../core/services/payroll.service';
import { ToastService } from '../../core/services/toast.service';
import {
  MONTHS,
  apiErrorMessage,
  currentMonthName,
  downloadBlob,
  previousYears,
  toIsoDate
} from '../../core/utils/format';
import { MoneyPipe } from '../../core/pipes/money.pipe';
import { AvatarBgPipe, AvatarFgPipe, InitialsPipe } from '../../core/pipes/avatar.pipe';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-payslips',
  standalone: true,
  imports: [
    DatePipe,
    RouterLink,
    EmptyStateComponent,
    MoneyPipe,
    InitialsPipe,
    AvatarBgPipe,
    AvatarFgPipe
  ],
  templateUrl: './payslips.component.html',
  styleUrl: './payslips.component.scss'
})
export class PayslipsComponent implements OnInit {
  private readonly payrollService = inject(PayrollService);
  private readonly employeeService = inject(EmployeeService);
  private readonly toast = inject(ToastService);
  private readonly route = inject(ActivatedRoute);

  readonly payrolls = signal<Page<Payroll> | null>(null);
  readonly employees = signal<Employee[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly downloading = signal(false);
  readonly monthName = currentMonthName();

  readonly monthFilter = signal<number | null>(new Date().getMonth() + 1);
  readonly yearFilter = signal<number>(new Date().getFullYear());
  readonly statusFilter = signal('');
  readonly employeeFilter = signal<number | null>(null);
  readonly searchTerm = signal('');
  readonly page = signal(0);
  readonly size = signal(10);

  readonly months = MONTHS;
  readonly years = previousYears(5);

  readonly activePayslip = signal<Payslip | null>(null);
  readonly payslipLoading = signal(false);

  readonly pageNumbers = computed(() => {
    const total = this.payrolls()?.totalPages ?? 0;
    const current = this.page();
    const pages: number[] = [];
    const start = Math.max(0, Math.min(current - 2, total - 5));
    for (let index = start; index < Math.min(total, start + 5); index++) {
      pages.push(index);
    }
    return pages;
  });

  readonly rangeLabel = computed(() => {
    const data = this.payrolls();
    if (!data || data.totalElements === 0) {
      return 'No payslips';
    }
    const start = data.number * data.size + 1;
    const end = start + data.numberOfElements - 1;
    return `Showing ${start}–${end} of ${data.totalElements}`;
  });

  readonly earnings = computed(() => {
    const payslip = this.activePayslip();
    if (!payslip) {
      return [];
    }
    const rows = [{ name: 'Basic salary', amount: payslip.basicSalary, bonus: false }];
    for (const allowance of payslip.allowances) {
      rows.push({ name: allowance.name, amount: allowance.amount, bonus: allowance.type === 'BONUS' });
    }
    return rows;
  });

  readonly totalEarnings = computed(() => {
    const payslip = this.activePayslip();
    return payslip ? payslip.grossSalary : 0;
  });

  readonly totalDeductions = computed(() => this.activePayslip()?.totalDeductions ?? 0);

  ngOnInit(): void {
    const payrollId = this.route.snapshot.queryParamMap.get('payrollId');
    const employeeId = this.route.snapshot.queryParamMap.get('employeeId');
    if (employeeId) {
      this.employeeFilter.set(Number(employeeId));
    }
    this.loadEmployees();
    this.load();
    if (payrollId) {
      this.openPayslip(Number(payrollId));
    }
  }

  loadEmployees(): void {
    this.employeeService.all().subscribe({
      next: list => this.employees.set(list),
      error: () => undefined
    });
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.payrollService.page({
      month: this.monthFilter(),
      year: this.yearFilter(),
      status: this.statusFilter() || undefined,
      employeeId: this.employeeFilter(),
      q: this.searchTerm() || undefined,
      page: this.page(),
      size: this.size()
    }).subscribe({
      next: page => {
        this.payrolls.set(page);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Unable to load payslips.'));
        this.loading.set(false);
      }
    });
  }

  onMonthChange(value: string): void {
    this.monthFilter.set(value ? Number(value) : null);
    this.page.set(0);
    this.load();
  }

  onYearChange(value: string): void {
    this.yearFilter.set(Number(value));
    this.page.set(0);
    this.load();
  }

  onStatusChange(value: string): void {
    this.statusFilter.set(value);
    this.page.set(0);
    this.load();
  }

  onEmployeeChange(value: string): void {
    this.employeeFilter.set(value ? Number(value) : null);
    this.page.set(0);
    this.load();
  }

  onSearch(value: string): void {
    this.searchTerm.set(value);
    this.page.set(0);
    this.load();
  }

  resetFilters(): void {
    this.monthFilter.set(null);
    this.yearFilter.set(new Date().getFullYear());
    this.statusFilter.set('');
    this.employeeFilter.set(null);
    this.searchTerm.set('');
    this.page.set(0);
    this.load();
  }

  changePage(page: number): void {
    if (page < 0 || page >= (this.payrolls()?.totalPages ?? 0)) {
      return;
    }
    this.page.set(page);
    this.load();
  }

  openPayslip(id: number): void {
    this.payslipLoading.set(true);
    this.payrollService.payslip(id).subscribe({
      next: payslip => {
        this.activePayslip.set(payslip);
        this.payslipLoading.set(false);
      },
      error: error => {
        this.payslipLoading.set(false);
        this.toast.error('Could not open payslip', apiErrorMessage(error));
      }
    });
  }

  closePayslip(): void {
    this.activePayslip.set(null);
  }

  print(): void {
    window.print();
  }

  downloadPdf(): void {
    const payslip = this.activePayslip();
    if (!payslip) {
      return;
    }
    this.downloading.set(true);
    this.payrollService.payslipPdf(payslip.payrollId).subscribe({
      next: blob => {
        this.downloading.set(false);
        const name = `Payslip-${payslip.employeeCode}-${payslip.payYear}-${String(payslip.payMonth).padStart(2, '0')}.pdf`;
        downloadBlob(blob, name);
        this.toast.success('PDF downloaded', name);
      },
      error: error => {
        this.downloading.set(false);
        this.toast.error('Download failed', apiErrorMessage(error));
      }
    });
  }

  statusLabel(status: string): string {
    return status === 'PAID' ? 'Paid' : 'Pending';
  }

  today(): string {
    return toIsoDate(new Date());
  }
}
