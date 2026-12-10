import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { filter, Subscription } from 'rxjs';
import { LayoutService } from '../../../core/services/layout.service';

@Component({
  selector: 'app-topbar',
  standalone: true,
  templateUrl: './topbar.component.html',
  styleUrl: './topbar.component.scss'
})
export class TopbarComponent implements OnInit, OnDestroy {
  private readonly router = inject(Router);
  readonly layout = inject(LayoutService);
  readonly pageTitle = signal('Dashboard');
  readonly currentMonth = new Date().toLocaleDateString('en-IN', { month: 'long', year: 'numeric' });
  private subscription?: Subscription;

  ngOnInit(): void {
    this.updateTitle();
    this.subscription = this.router.events
      .pipe(filter(event => event instanceof NavigationEnd))
      .subscribe(() => this.updateTitle());
  }

  ngOnDestroy(): void {
    this.subscription?.unsubscribe();
  }

  search(event: Event): void {
    event.preventDefault();
    const form = event.target as HTMLFormElement;
    const input = form.querySelector('input') as HTMLInputElement | null;
    const value = input?.value.trim() ?? '';
    this.router.navigate(['/employees'], { queryParams: value ? { q: value } : {} });
    if (input) {
      input.value = '';
    }
  }

  private updateTitle(): void {
    let route = this.router.routerState.snapshot.root;
    while (route.firstChild) {
      route = route.firstChild;
    }
    this.pageTitle.set((route.data['title'] as string) ?? 'Dashboard');
  }
}
