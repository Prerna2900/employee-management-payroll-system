import { HttpClient } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { DashboardSummary, Settings } from '../models/payroll.models';

@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);

  summary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>('/api/dashboard/summary');
  }
}

@Injectable({ providedIn: 'root' })
export class SettingsService {
  private readonly http = inject(HttpClient);
  private readonly state = signal<Settings | null>(null);

  readonly settings = this.state.asReadonly();

  load(): Observable<Settings> {
    return this.http.get<Settings>('/api/settings').pipe(tap(settings => this.state.set(settings)));
  }

  update(body: Settings): Observable<Settings> {
    return this.http.put<Settings>('/api/settings', body).pipe(tap(settings => this.state.set(settings)));
  }
}
