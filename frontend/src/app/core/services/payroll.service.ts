import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  AnnualExpenseReport,
  DepartmentStat,
  Page,
  Payroll,
  PayrollGenerationResult,
  Payslip,
  SalarySummaryRow
} from '../models/payroll.models';

export interface PayrollQuery {
  month?: number | null;
  year?: number | null;
  status?: string;
  departmentId?: number | null;
  employeeId?: number | null;
  q?: string;
  page: number;
  size: number;
  sortBy?: string;
  direction?: string;
}

@Injectable({ providedIn: 'root' })
export class PayrollService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/payroll';

  page(query: PayrollQuery): Observable<Page<Payroll>> {
    let params = new HttpParams()
      .set('page', query.page)
      .set('size', query.size)
      .set('sortBy', query.sortBy ?? 'payYear')
      .set('direction', query.direction ?? 'desc');
    if (query.month) {
      params = params.set('month', query.month);
    }
    if (query.year) {
      params = params.set('year', query.year);
    }
    if (query.status) {
      params = params.set('status', query.status);
    }
    if (query.departmentId) {
      params = params.set('departmentId', query.departmentId);
    }
    if (query.employeeId) {
      params = params.set('employeeId', query.employeeId);
    }
    if (query.q) {
      params = params.set('q', query.q);
    }
    return this.http.get<Page<Payroll>>(this.base, { params });
  }

  get(id: number): Observable<Payroll> {
    return this.http.get<Payroll>(`${this.base}/${id}`);
  }

  byEmployee(employeeId: number): Observable<Payroll[]> {
    return this.http.get<Payroll[]>(`${this.base}/employee/${employeeId}`);
  }

  monthly(year: number, month: number): Observable<Payroll[]> {
    const params = new HttpParams().set('year', year).set('month', month);
    return this.http.get<Payroll[]>(`${this.base}/monthly`, { params });
  }

  generate(body: { employeeId: number; month: number; year: number }): Observable<Payroll> {
    return this.http.post<Payroll>(`${this.base}/generate`, body);
  }

  generateAll(body: { month: number; year: number }): Observable<PayrollGenerationResult> {
    return this.http.post<PayrollGenerationResult>(`${this.base}/generate-all`, body);
  }

  updateStatus(id: number, body: { status: string; paymentDate?: string | null }): Observable<Payroll> {
    return this.http.put<Payroll>(`${this.base}/${id}/status`, body);
  }

  delete(id: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.base}/${id}`);
  }

  payslip(id: number): Observable<Payslip> {
    return this.http.get<Payslip>(`${this.base}/${id}/payslip`);
  }

  payslipPdf(id: number): Observable<Blob> {
    return this.http.get(`${this.base}/${id}/payslip/pdf`, { responseType: 'blob' });
  }
}

@Injectable({ providedIn: 'root' })
export class ReportService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/reports';

  monthlyExpenses(year: number): Observable<AnnualExpenseReport> {
    return this.http.get<AnnualExpenseReport>(`${this.base}/monthly-expenses`, {
      params: { year }
    });
  }

  departmentDistribution(): Observable<DepartmentStat[]> {
    return this.http.get<DepartmentStat[]>(`${this.base}/department-distribution`);
  }

  salarySummary(): Observable<SalarySummaryRow[]> {
    return this.http.get<SalarySummaryRow[]>(`${this.base}/salary-summary`);
  }

  pendingPayments(): Observable<Payroll[]> {
    return this.http.get<Payroll[]>(`${this.base}/pending-payments`);
  }
}
