import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  Department,
  Employee,
  Payroll,
  Page,
  PayrollGenerationResult
} from '../../core/models/payroll.models';
import { DepartmentService, EmployeeService } from '../../core/services/employee.service';
import { PayrollService } from '../../core/services/payroll.service';
import { ConfirmService } from '../../core/services/confirm.service';
import { ToastService } from '../../core/services/toast.service';
import {
  MONTHS,
  apiErrorMessage,
  currentMonthName,
  previousYears,
  toIsoDate
} from '../../core/utils/format';
import { MoneyPipe } from '../../core/pipes/money.pipe';
import { AvatarBgPipe, AvatarFgPipe, InitialsPipe } from '../../core/pipes/avatar.pipe';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-payroll',
  standalone: true,
  imports: [
    ReactiveFormsModule,
    RouterLink,
    EmptyStateComponent,
    MoneyPipe,
    InitialsPipe,
    AvatarBgPipe,
    AvatarFgPipe
  ],
  templateUrl: './payroll.component.html',
  styleUrl: './payroll.component.scss'
})
export class PayrollComponent implements OnInit {
  private readonly payrollService = inject(PayrollService);
  private readonly employeeService = inject(EmployeeService);
  private readonly departmentService = inject(DepartmentService);
  private readonly confirmService = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);

  readonly payrolls = signal<Page<Payroll> | null>(null);
  readonly employees = signal<Employee[]>([]);
  readonly departments = signal<Department[]>([]);
  readonly loading = signal(true);
  readonly generating = signal(false);
  readonly error = signal('');
  readonly monthName = currentMonthName();

  readonly monthFilter = signal<number>(new Date().getMonth() + 1);
  readonly yearFilter = signal<number>(new Date().getFullYear());
  readonly statusFilter = signal('');
  readonly departmentFilter = signal<number | null>(null);
  readonly searchTerm = signal('');
  readonly employeeFilter = signal<number | null>(null);
  readonly page = signal(0);
  readonly size = signal(10);

  readonly showGenerateModal = signal(false);
  readonly generateMode = signal<'single' | 'all'>('all');
  readonly generationResult = signal<PayrollGenerationResult | null>(null);

  readonly showPayModal = signal(false);
  readonly payingPayroll = signal<Payroll | null>(null);

  readonly months = MONTHS;
  readonly years = previousYears(5);

  readonly generateForm = this.fb.nonNullable.group({
    employeeId: [0, [Validators.required]],
    month: [new Date().getMonth() + 1, [Validators.required]],
    year: [new Date().getFullYear(), [Validators.required]]
  });

  readonly payForm = this.fb.nonNullable.group({
    paymentDate: [toIsoDate(new Date()), [Validators.required]]
  });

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
      return 'No payroll records';
    }
    const start = data.number * data.size + 1;
    const end = start + data.numberOfElements - 1;
    return `Showing ${start}–${end} of ${data.totalElements}`;
  });

  readonly periodNet = computed(() =>
    (this.payrolls()?.content ?? []).reduce((sum, item) => sum + item.netSalary, 0));

  readonly pendingCount = computed(() =>
    (this.payrolls()?.content ?? []).filter(item => item.paymentStatus === 'PENDING').length);

  readonly activeEmployees = computed(() =>
    this.employees().filter(employee => employee.employmentStatus !== 'TERMINATED'));

  readonly selectedEmployeePayroll = computed(() => {
    const employeeId = this.employeeFilter();
    if (!employeeId) {
      return null;
    }
    return this.employees().find(employee => employee.id === employeeId) ?? null;
  });

  ngOnInit(): void {
    const employeeId = this.route.snapshot.queryParamMap.get('employeeId');
    if (employeeId) {
      this.employeeFilter.set(Number(employeeId));
    }
    this.loadEmployees();
    this.loadDepartments();
    this.load();
  }

  loadEmployees(): void {
    this.employeeService.all().subscribe({
      next: list => this.employees.set(list),
      error: () => undefined
    });
  }

  loadDepartments(): void {
    this.departmentService.list().subscribe({
      next: list => this.departments.set(list),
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
      departmentId: this.departmentFilter(),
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
        this.error.set(apiErrorMessage(error, 'Unable to load payroll.'));
        this.loading.set(false);
      }
    });
  }

  onMonthChange(value: string): void {
    this.monthFilter.set(Number(value));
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

  onDepartmentChange(value: string): void {
    this.departmentFilter.set(value ? Number(value) : null);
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
    this.monthFilter.set(new Date().getMonth() + 1);
    this.yearFilter.set(new Date().getFullYear());
    this.statusFilter.set('');
    this.departmentFilter.set(null);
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

  openGenerate(mode: 'single' | 'all' = 'all'): void {
    this.generateMode.set(mode);
    this.generationResult.set(null);
    this.generateForm.reset({
      employeeId: this.employeeFilter() ?? this.activeEmployees()[0]?.id ?? 0,
      month: this.monthFilter(),
      year: this.yearFilter()
    });
    this.showGenerateModal.set(true);
  }

  closeGenerate(): void {
    this.showGenerateModal.set(false);
  }

  runGeneration(): void {
    const value = this.generateForm.getRawValue();
    if (!value.month || !value.year) {
      return;
    }
    if (this.generateMode() === 'single' && !value.employeeId) {
      this.toast.error('Select an employee', 'Choose who this payroll run is for.');
      return;
    }
    this.generating.set(true);
    this.generationResult.set(null);

    const month = Number(value.month);
    const year = Number(value.year);

    if (this.generateMode() === 'single') {
      this.payrollService.generate({ employeeId: Number(value.employeeId), month, year }).subscribe({
        next: payroll => {
          this.generating.set(false);
          this.showGenerateModal.set(false);
          this.toast.success('Payroll generated', `${payroll.employeeName} · ${payroll.monthLabel}`);
          this.monthFilter.set(month);
          this.yearFilter.set(year);
          this.page.set(0);
          this.load();
        },
        error: error => {
          this.generating.set(false);
          this.toast.error('Generation failed', apiErrorMessage(error));
        }
      });
      return;
    }

    this.payrollService.generateAll({ month, year }).subscribe({
      next: result => {
        this.generating.set(false);
        this.generationResult.set(result);
        this.monthFilter.set(month);
        this.yearFilter.set(year);
        this.page.set(0);
        this.load();
        if (result.generated > 0) {
          this.toast.success('Payroll generated', `${result.generated} payslip${result.generated === 1 ? '' : 's'} created.`);
        } else {
          this.toast.info('Nothing to generate', 'Every active employee already has payroll for this period.');
        }
      },
      error: error => {
        this.generating.set(false);
        this.toast.error('Generation failed', apiErrorMessage(error));
      }
    });
  }

  openPay(payroll: Payroll): void {
    this.payingPayroll.set(payroll);
    this.payForm.reset({ paymentDate: toIsoDate(new Date()) });
    this.showPayModal.set(true);
  }

  closePay(): void {
    this.showPayModal.set(false);
  }

  confirmPay(): void {
    const payroll = this.payingPayroll();
    if (!payroll || this.payForm.invalid) {
      return;
    }
    const date = this.payForm.getRawValue().paymentDate;
    this.payrollService.updateStatus(payroll.id, { status: 'PAID', paymentDate: date }).subscribe({
      next: () => {
        this.showPayModal.set(false);
        this.toast.success('Marked as paid', `${payroll.employeeName}'s payslip is now paid.`);
        this.load();
      },
      error: error => this.toast.error('Could not update status', apiErrorMessage(error))
    });
  }

  markPending(payroll: Payroll): void {
    this.payrollService.updateStatus(payroll.id, { status: 'PENDING', paymentDate: null }).subscribe({
      next: () => {
        this.toast.info('Marked as pending', `${payroll.employeeName}'s payslip is pending again.`);
        this.load();
      },
      error: error => this.toast.error('Could not update status', apiErrorMessage(error))
    });
  }

  async remove(payroll: Payroll): Promise<void> {
    const confirmed = await this.confirmService.confirm({
      title: 'Delete payroll record?',
      message: `${payroll.employeeName} · ${payroll.monthLabel}. This cannot be undone.`,
      confirmLabel: 'Delete record',
      tone: 'danger'
    });
    if (!confirmed) {
      return;
    }
    this.payrollService.delete(payroll.id).subscribe({
      next: () => {
        this.toast.success('Payroll deleted');
        this.load();
      },
      error: error => this.toast.error('Delete failed', apiErrorMessage(error))
    });
  }

  statusLabel(status: string): string {
    return status === 'PAID' ? 'Paid' : 'Pending';
  }
}
