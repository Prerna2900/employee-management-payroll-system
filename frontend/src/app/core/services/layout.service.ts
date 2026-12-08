import { Injectable, signal } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class LayoutService {
  readonly collapsed = signal(localStorage.getItem('payroll.sidebar.collapsed') === '1');
  readonly mobileOpen = signal(false);

  toggleCollapsed(): void {
    const next = !this.collapsed();
    this.collapsed.set(next);
    localStorage.setItem('payroll.sidebar.collapsed', next ? '1' : '0');
  }

  toggleMobile(): void {
    this.mobileOpen.update(open => !open);
  }

  closeMobile(): void {
    this.mobileOpen.set(false);
  }
}
