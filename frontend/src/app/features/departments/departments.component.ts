import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Department } from '../../core/models/payroll.models';
import { DepartmentService } from '../../core/services/employee.service';
import { ConfirmService } from '../../core/services/confirm.service';
import { ToastService } from '../../core/services/toast.service';
import { apiErrorMessage } from '../../core/utils/format';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-departments',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, EmptyStateComponent],
  templateUrl: './departments.component.html',
  styleUrl: './departments.component.scss'
})
export class DepartmentsComponent implements OnInit {
  private readonly departmentService = inject(DepartmentService);
  private readonly confirmService = inject(ConfirmService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly departments = signal<Department[]>([]);
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');
  readonly showModal = signal(false);
  readonly editingId = signal<number | null>(null);

  readonly totalEmployees = computed(() =>
    this.departments().reduce((sum, dept) => sum + dept.employeeCount, 0));

  readonly largestDept = computed(() => {
    const list = [...this.departments()].sort((a, b) => b.employeeCount - a.employeeCount);
    return list[0]?.name ?? '—';
  });

  readonly form = this.fb.nonNullable.group({
    name: ['', [Validators.required, Validators.maxLength(80)]],
    description: ['', [Validators.maxLength(255)]]
  });

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.error.set('');
    this.departmentService.list().subscribe({
      next: list => {
        this.departments.set(list);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Unable to load departments.'));
        this.loading.set(false);
      }
    });
  }

  openCreate(): void {
    this.editingId.set(null);
    this.form.reset({ name: '', description: '' });
    this.showModal.set(true);
  }

  openEdit(department: Department): void {
    this.editingId.set(department.id);
    this.form.reset({ name: department.name, description: department.description ?? '' });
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
    const value = this.form.getRawValue();
    const body = { name: value.name, description: value.description || null };
    const id = this.editingId();
    const request$ = id
      ? this.departmentService.update(id, body)
      : this.departmentService.create(body);

    request$.subscribe({
      next: () => {
        this.saving.set(false);
        this.showModal.set(false);
        this.toast.success(id ? 'Department updated' : 'Department created', `${value.name} is ready.`);
        this.load();
      },
      error: error => {
        this.saving.set(false);
        this.toast.error('Could not save department', apiErrorMessage(error));
      }
    });
  }

  async remove(department: Department): Promise<void> {
    if (department.employeeCount > 0) {
      this.toast.error('Department in use', `${department.name} still has ${department.employeeCount} employees. Reassign them first.`);
      return;
    }
    const confirmed = await this.confirmService.confirm({
      title: 'Delete department?',
      message: `${department.name} will be permanently removed.`,
      confirmLabel: 'Delete department',
      tone: 'danger'
    });
    if (!confirmed) {
      return;
    }
    this.departmentService.delete(department.id).subscribe({
      next: () => {
        this.toast.success('Department deleted');
        this.load();
      },
      error: error => this.toast.error('Delete failed', apiErrorMessage(error))
    });
  }

  avatarColor(index: number): string {
    const tones = ['#ede9fe', '#dbeafe', '#dcfce7', '#fef3c7', '#ffe4e6', '#cffafe'];
    return tones[index % tones.length];
  }

  iconColor(index: number): string {
    const tones = ['#6d28d9', '#1d4ed8', '#047857', '#b45309', '#be123c', '#0e7490'];
    return tones[index % tones.length];
  }

  deptIcon(name: string): string {
    const key = name.toLowerCase();
    if (key.includes('engineer') || key.includes('tech')) {
      return 'bi-code-slash';
    }
    if (key.includes('human') || key.includes('hr') || key.includes('people')) {
      return 'bi-person-hearts';
    }
    if (key.includes('financ') || key.includes('account')) {
      return 'bi-calculator';
    }
    if (key.includes('sales')) {
      return 'bi-graph-up-arrow';
    }
    if (key.includes('market')) {
      return 'bi-megaphone';
    }
    if (key.includes('operat') || key.includes('support')) {
      return 'bi-gear-wide-connected';
    }
    return 'bi-diagram-3';
  }
}
