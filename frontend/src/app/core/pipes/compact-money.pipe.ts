import { inject, Pipe, PipeTransform } from '@angular/core';
import { SettingsService } from '../services/settings.service';
import { compactMoney } from '../utils/format';

@Pipe({
  name: 'compactMoney',
  standalone: true,
  pure: false
})
export class CompactMoneyPipe implements PipeTransform {
  private readonly settingsService = inject(SettingsService);

  transform(value: number | null | undefined): string {
    return compactMoney(value, this.settingsService.settings()?.currencySymbol ?? '₹');
  }
}
