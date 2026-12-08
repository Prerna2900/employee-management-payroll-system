import { inject, Pipe, PipeTransform } from '@angular/core';
import { SettingsService } from '../services/settings.service';

@Pipe({
  name: 'money',
  standalone: true,
  pure: false
})
export class MoneyPipe implements PipeTransform {
  private readonly settingsService = inject(SettingsService);

  transform(value: number | string | null | undefined, withSymbol = true): string {
    const amount = Number(value ?? 0);
    const symbol = this.settingsService.settings()?.currencySymbol ?? '₹';
    const formatted = new Intl.NumberFormat('en-IN', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    }).format(Number.isFinite(amount) ? amount : 0);
    return withSymbol ? `${symbol}${formatted}` : formatted;
  }
}
