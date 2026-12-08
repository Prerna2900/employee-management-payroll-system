import { Component, computed, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { LayoutService } from '../../../core/services/layout.service';
import { SettingsService } from '../../../core/services/settings.service';

interface NavItem {
  label: string;
  icon: string;
  route: string;
}

@Component({
  selector: 'app-sidebar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.scss'
})
export class SidebarComponent {
  readonly layout = inject(LayoutService);
  private readonly settingsService = inject(SettingsService);

  readonly companyName = computed(() =>
    this.settingsService.settings()?.companyName ?? 'Nexus Technologies');

  readonly navItems: NavItem[] = [
    { label: 'Dashboard', icon: 'bi-grid-1x2-fill', route: '/' },
    { label: 'Employees', icon: 'bi-people-fill', route: '/employees' },
    { label: 'Departments', icon: 'bi-diagram-3-fill', route: '/departments' },
    { label: 'Payroll', icon: 'bi-cash-stack', route: '/payroll' },
    { label: 'Payslips', icon: 'bi-file-earmark-text-fill', route: '/payslips' },
    { label: 'Reports', icon: 'bi-graph-up-arrow', route: '/reports' },
    { label: 'Settings', icon: 'bi-gear-fill', route: '/settings' }
  ];
}
