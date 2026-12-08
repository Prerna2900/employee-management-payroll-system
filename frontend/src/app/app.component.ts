import { Component, OnInit, inject } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { LayoutService } from './core/services/layout.service';
import { SettingsService } from './core/services/settings.service';
import { SidebarComponent } from './shared/layout/sidebar/sidebar.component';
import { TopbarComponent } from './shared/layout/topbar/topbar.component';
import { ToastComponent } from './shared/components/toast/toast.component';
import { ConfirmDialogComponent } from './shared/components/confirm-dialog/confirm-dialog.component';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    RouterOutlet,
    SidebarComponent,
    TopbarComponent,
    ToastComponent,
    ConfirmDialogComponent
  ],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss'
})
export class App implements OnInit {
  readonly layout = inject(LayoutService);
  private readonly settingsService = inject(SettingsService);
  readonly year = new Date().getFullYear();

  ngOnInit(): void {
    this.settingsService.load().subscribe({ error: () => undefined });
  }
}
