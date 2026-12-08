import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import {
  Allowance,
  AllowanceType,
  Deduction,
  EmployeeDetail,
  Payroll
} from '../../../core/models/payroll.models';
import { EmployeeService } from '../../../core/services/employee.service';
import { PayrollService } from '../../../core/services/payroll.service';
import { ConfirmService } from '../../../core/services/confirm.service';
import { ToastService } from '../../../core/services/toast.service';
import { apiErrorMessage, employmentStatusLabel, paymentStatusLabel } from '../../../core/utils/format';
import { AvatarBgPipe, AvatarFgPipe, InitialsPipe } from '../../../core/pipes/avatar.pipe';
import { MoneyPipe } from '../../../core/pipes/money.pipe';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

type EditingKind = 'allowance' | 'deduction';

@Component({
  selector: 'app-employee-detail',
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
  templateUrl: './employee-detail.component.html',
  styleUrl: './employee-detail.component.scss'
})
export class EmployeeDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly employeeService = inject(EmployeeService);
  private readonly payrollService = inject(PayrollService);
  private readonly confirmService = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly employee = signal<EmployeeDetail | null>(null);
  readonly payrolls = signal<Payroll[]>([]);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly saving = signal(false);

  readonly showComponentModal = signal(false);
  readonly editingKind = signal<EditingKind>('allowance');
  readonly editingComponentId = signal<number | null>(null);

  readonly componentForm = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(80)]],
    amount: [0, [Validators.required, Validators.min(1)]],
    type: ['ALLOWANCE' as AllowanceType]
  });

  readonly grossSalary = computed(() => {
    const employee = this.employee();
    if (!employee) {
      return 0;
    }
    return employee.basicSalary + employee.totalAllowances + employee.totalBonuses;
  });

  readonly monthlyCtc = computed(() => {
    const employee = this.employee();
    if (!employee) {
      return 0;
    }
    return employee.basicSalary + employee.totalAllowances + employee.totalBonuses;
  });

  readonly tenure = computed(() => {
    const joining = this.employee()?.joiningDate;
    if (!joining) {
      return '';
    }
    const start = new Date(joining);
    const now = new Date();
    let months = (now.getFullYear() - start.getFullYear()) * 12 + (now.getMonth() - start.getMonth());
    months = Math.max(0, months);
    const years = Math.floor(months / 12);
    const rest = months % 12;
    if (years === 0) {
      return `${rest} month${rest === 1 ? '' : 's'}`;
    }
    return `${years} yr${years === 1 ? '' : 's'}${rest ? ` ${rest} mo` : ''}`;
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.loading.set(true);
    this.error.set('');
    this.employeeService.get(id).subscribe({
      next: employee => {
        this.employee.set(employee);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Unable to load this employee.'));
        this.loading.set(false);
      }
    });
    this.payrollService.byEmployee(id).subscribe({
      next: payrolls => this.payrolls.set(payrolls),
      error: () => undefined
    });
  }

  statusLabel(status: string): string {
    return employmentStatusLabel(status);
  }

  paymentLabel(status: string): string {
    return paymentStatusLabel(status);
  }

  openAddAllowance(): void {
    this.editingKind.set('allowance');
    this.editingComponentId.set(null);
    this.componentForm.reset({ name: '', amount: 0, type: 'ALLOWANCE' });
    this.showComponentModal.set(true);
  }

  openAddDeduction(): void {
    this.editingKind.set('deduction');
    this.editingComponentId.set(null);
    this.componentForm.reset({ name: '', amount: 0, type: 'ALLOWANCE' });
    this.showComponentModal.set(true);
  }

  openEditAllowance(allowance: Allowance): void {
    this.editingKind.set('allowance');
    this.editingComponentId.set(allowance.id);
    this.componentForm.reset({ name: allowance.name, amount: allowance.amount, type: allowance.type });
    this.showComponentModal.set(true);
  }

  openEditDeduction(deduction: Deduction): void {
    this.editingKind.set('deduction');
    this.editingComponentId.set(deduction.id);
    this.componentForm.reset({ name: deduction.name, amount: deduction.amount, type: 'ALLOWANCE' });
    this.showComponentModal.set(true);
  }

  closeComponentModal(): void {
    this.showComponentModal.set(false);
  }

  submitComponent(): void {
    const employee = this.employee();
    if (!employee || this.componentForm.invalid) {
      this.componentForm.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const value = this.componentForm.getRawValue();
    const id = this.editingComponentId();
    const kind = this.editingKind();

    let request$;
    if (kind === 'allowance') {
      const body = { name: value.name, amount: Number(value.amount), type: value.type };
      request$ = id
        ? this.employeeService.updateAllowance(employee.id, id, body)
        : this.employeeService.addAllowance(employee.id, body);
    } else {
      const body = { name: value.name, amount: Number(value.amount) };
      request$ = id
        ? this.employeeService.updateDeduction(employee.id, id, body)
        : this.employeeService.addDeduction(employee.id, body);
    }

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showComponentModal.set(false);
        this.toast.success(kind === 'allowance' ? 'Allowance saved' : 'Deduction saved');
        this.load();
      },
      error: error => {
        this.saving.set(false);
        this.toast.error('Could not save', apiErrorMessage(error));
      }
    });
  }

  async removeAllowance(allowance: Allowance): Promise<void> {
    const employee = this.employee();
    if (!employee) {
      return;
    }
    const confirmed = await this.confirmService.confirm({
      title: 'Remove allowance?',
      message: `"${allowance.name}" will be removed from ${employee.fullName}'s salary structure.`,
      confirmLabel: 'Remove',
      tone: 'danger'
    });
    if (!confirmed) {
      return;
    }
    this.employeeService.deleteAllowance(employee.id, allowance.id).subscribe({
      next: () => {
        this.toast.success('Allowance removed');
        this.load();
      },
      error: error => this.toast.error('Delete failed', apiErrorMessage(error))
    });
  }

  async removeDeduction(deduction: Deduction): Promise<void> {
    const employee = this.employee();
    if (!employee) {
      return;
    }
    const confirmed = await this.confirmService.confirm({
      title: 'Remove deduction?',
      message: `"${deduction.name}" will be removed from ${employee.fullName}'s salary structure.`,
      confirmLabel: 'Remove',
      tone: 'danger'
    });
    if (!confirmed) {
      return;
    }
    this.employeeService.deleteDeduction(employee.id, deduction.id).subscribe({
      next: () => {
        this.toast.success('Deduction removed');
        this.load();
      },
      error: error => this.toast.error('Delete failed', apiErrorMessage(error))
    });
  }
}
