import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Settings } from '../../core/models/payroll.models';
import { SettingsService } from '../../core/services/settings.service';
import { ToastService } from '../../core/services/toast.service';
import { apiErrorMessage } from '../../core/utils/format';
import { MoneyPipe } from '../../core/pipes/money.pipe';

@Component({
  selector: 'app-settings',
  standalone: true,
  imports: [ReactiveFormsModule, MoneyPipe],
  templateUrl: './settings.component.html',
  styleUrl: './settings.component.scss'
})
export class SettingsComponent implements OnInit {
  private readonly settingsService = inject(SettingsService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);

  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly error = signal('');

  readonly form = this.fb.nonNullable.group({
    companyName: ['', [Validators.required, Validators.maxLength(120)]],
    companyEmail: ['', [Validators.email]],
    companyPhone: [''],
    companyAddress: [''],
    currencyCode: ['INR', [Validators.required, Validators.maxLength(5)]],
    currencySymbol: ['₹', [Validators.required, Validators.maxLength(4)]],
    taxRate: [10, [Validators.required, Validators.min(0), Validators.max(60)]],
    payDay: [28, [Validators.required, Validators.min(1), Validators.max(31)]]
  });

  readonly taxPreview = computed(() => {
    const rate = Number(this.form.controls.taxRate.value) || 0;
    return Math.round((120000 * rate) / 100);
  });

  readonly sampleGross = 120000;

  ngOnInit(): void {
    this.settingsService.load().subscribe({
      next: settings => {
        this.patch(settings);
        this.loading.set(false);
      },
      error: error => {
        this.error.set(apiErrorMessage(error, 'Unable to load settings.'));
        this.loading.set(false);
      }
    });
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const value = this.form.getRawValue();
    const body: Settings = {
      companyName: value.companyName,
      companyEmail: value.companyEmail || null,
      companyPhone: value.companyPhone || null,
      companyAddress: value.companyAddress || null,
      currencyCode: value.currencyCode.toUpperCase(),
      currencySymbol: value.currencySymbol,
      taxRate: Number(value.taxRate),
      payDay: Number(value.payDay)
    };
    this.settingsService.update(body).subscribe({
      next: () => {
        this.saving.set(false);
        this.toast.success('Settings saved', 'New payroll records will use these values.');
      },
      error: error => {
        this.saving.set(false);
        this.toast.error('Could not save settings', apiErrorMessage(error));
      }
    });
  }

  reset(): void {
    const current = this.settingsService.settings();
    if (current) {
      this.patch(current);
      this.toast.info('Changes discarded');
    }
  }

  private patch(settings: Settings): void {
    this.form.reset({
      companyName: settings.companyName,
      companyEmail: settings.companyEmail ?? '',
      companyPhone: settings.companyPhone ?? '',
      companyAddress: settings.companyAddress ?? '',
      currencyCode: settings.currencyCode,
      currencySymbol: settings.currencySymbol,
      taxRate: settings.taxRate,
      payDay: settings.payDay
    });
  }
}
