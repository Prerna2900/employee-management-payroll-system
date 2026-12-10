import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Department, Employee, EmploymentStatus, Page } from '../../../core/models/payroll.models';
import { DepartmentService, EmployeeService } from '../../../core/services/employee.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { ToastService } from '../../../core/services/toast.service';
import { apiErrorMessage, apiFieldErrors, employmentStatusLabel } from '../../../core/utils/format';
import { AvatarBgPipe, AvatarFgPipe, InitialsPipe } from '../../../core/pipes/avatar.pipe';
import { MoneyPipe } from '../../../core/pipes/money.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-employee-list',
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
  templateUrl: './employee-list.component.html',
  styleUrl: './employee-list.component.scss'
})
export class EmployeeListComponent implements OnInit {
  private readonly employeeService = inject(EmployeeService);
  private readonly departmentService = inject(DepartmentService);
  private readonly confirmService = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly employees = signal<Page<Employee> | null>(null);
  readonly departments = signal<Department[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly showModal = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly fieldErrors = signal<Record<string, string>>({});

  readonly searchTerm = signal('');
  readonly departmentFilter = signal<number | null>(null);
  readonly statusFilter = signal('');
  readonly page = signal(0);
  readonly size = signal(8);
  readonly sortBy = signal<'fullName' | 'createdAt' | 'basicSalary'>('createdAt');
  readonly direction = signal<'asc' | 'desc'>('desc');

  readonly statuses: EmploymentStatus[] = ['ACTIVE', 'ON_LEAVE', 'INACTIVE', 'TERMINATED'];

  readonly form = this.fb.nonNullable.group({
    firstName: ['', [Validators.required, Validators.maxLength(60)]],
    lastName: ['', [Validators.required, Validators.maxLength(60)]],
    email: ['', [Validators.required, Validators.email]],
    phone: [''],
    address: [''],
    departmentId: [0, [Validators.required, Validators.min(1)]],
    designation: ['', [Validators.required, Validators.maxLength(80)]],
    joiningDate: [new Date().toISOString().slice(0, 10), [Validators.required]],
    basicSalary: [0, [Validators.required, Validators.min(1)]],
    employmentStatus: ['ACTIVE' as EmploymentStatus, [Validators.required]]
  });

  readonly pageNumbers = computed(() => {
    const total = this.employees()?.totalPages ?? 0;
    const current = this.page();
    const pages: number[] = [];
    const start = Math.max(0, Math.min(current - 2, total - 5));
    for (let index = start; index < Math.min(total, start + 5); index++) {
      pages.push(index);
    }
    return pages;
  });

  readonly rangeLabel = computed(() => {
    const data = this.employees();
    if (!data || data.totalElements === 0) {
      return 'No employees';
    }
    const start = data.number * data.size + 1;
    const end = start + data.numberOfElements - 1;
    return `Showing ${start}–${end} of ${data.totalElements}`;
  });

  ngOnInit(): void {
    // React to query-param changes (not just the first load) so the topbar
    // search and department "View" links keep working while already on this page.
    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe(params => {
        this.searchTerm.set(params.get('q') ?? '');
        const departmentParam = params.get('departmentId');
        const departmentId = departmentParam ? Number(departmentParam) : NaN;
        this.departmentFilter.set(Number.isFinite(departmentId) && departmentId > 0 ? departmentId : null);
        this.page.set(0);
        this.load();
      });
    this.loadDepartments();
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
    this.employeeService.page({
      q: this.searchTerm() || undefined,
      departmentId: this.departmentFilter(),
      status: this.statusFilter() || undefined,
      page: this.page(),
      size: this.size(),
      sortBy: this.sortBy(),
      direction: this.direction()
    }).subscribe({
      next: page => {
        this.employees.set(page);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Unable to load employees.'));
        this.loading.set(false);
      }
    });
  }

  onSearch(value: string): void {
    this.searchTerm.set(value);
    this.page.set(0);
    this.load();
  }

  onDepartmentChange(value: string): void {
    this.departmentFilter.set(value ? Number(value) : null);
    this.page.set(0);
    this.load();
  }

  onStatusChange(value: string): void {
    this.statusFilter.set(value);
    this.page.set(0);
    this.load();
  }

  resetFilters(): void {
    this.searchTerm.set('');
    this.departmentFilter.set(null);
    this.statusFilter.set('');
    this.page.set(0);
    this.load();
  }

  changePage(page: number): void {
    if (page < 0 || page >= (this.employees()?.totalPages ?? 0)) {
      return;
    }
    this.page.set(page);
    this.load();
  }

  openCreate(): void {
    this.editingId.set(null);
    this.fieldErrors.set({});
    this.form.reset({
      firstName: '',
      lastName: '',
      email: '',
      phone: '',
      address: '',
      departmentId: this.departments()[0]?.id ?? 0,
      designation: '',
      joiningDate: new Date().toISOString().slice(0, 10),
      basicSalary: 45000,
      employmentStatus: 'ACTIVE'
    });
    this.showModal.set(true);
  }

  openEdit(employee: Employee): void {
    this.editingId.set(employee.id);
    this.fieldErrors.set({});
    this.form.reset({
      firstName: employee.firstName,
      lastName: employee.lastName,
      email: employee.email,
      phone: employee.phone ?? '',
      address: employee.address ?? '',
      departmentId: employee.departmentId,
      designation: employee.designation,
      joiningDate: employee.joiningDate,
      basicSalary: employee.basicSalary,
      employmentStatus: employee.employmentStatus
    });
    this.showModal.set(true);
  }

  closeModal(): void {
    this.showModal.set(false);
  }

  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    this.fieldErrors.set({});
    const value = this.form.getRawValue();
    const body = {
      ...value,
      phone: value.phone || null,
      address: value.address || null,
      basicSalary: Number(value.basicSalary)
    };
    const id = this.editingId();
    const request$ = id
      ? this.employeeService.update(id, body)
      : this.employeeService.create(body);

    request$.subscribe({
      next: employee => {
        this.saving.set(false);
        this.showModal.set(false);
        this.toast.success(
          id ? 'Employee updated' : 'Employee added',
          `${employee.fullName} was ${id ? 'updated' : 'added'} successfully.`
        );
        this.load();
      },
      error: error => {
        this.saving.set(false);
        this.fieldErrors.set(apiFieldErrors(error));
        this.toast.error('Could not save employee', apiErrorMessage(error));
      }
    });
  }

  async remove(employee: Employee): Promise<void> {
    const confirmed = await this.confirmService.confirm({
      title: 'Delete employee?',
      message: `This will permanently remove ${employee.fullName} and their salary components. Payroll history will also be deleted.`,
      confirmLabel: 'Delete employee',
      tone: 'danger'
    });
    if (!confirmed) {
      return;
    }
    this.employeeService.delete(employee.id).subscribe({
      next: () => {
        this.toast.success('Employee deleted', `${employee.fullName} has been removed.`);
        this.load();
      },
      error: error => this.toast.error('Delete failed', apiErrorMessage(error))
    });
  }

  statusLabel(status: string): string {
    return employmentStatusLabel(status);
  }

  fieldError(name: string): string {
    return this.fieldErrors()[name] ?? '';
  }

  initialsOf(name: string): string {
    return name;
  }
}
