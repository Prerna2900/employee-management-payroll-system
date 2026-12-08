import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import {
  Allowance,
  AllowanceType,
  Deduction,
  Department,
  Employee,
  EmployeeDetail,
  EmployeeRequest,
  Page
} from '../models/payroll.models';

export interface EmployeeQuery {
  q?: string;
  departmentId?: number | null;
  status?: string;
  page: number;
  size: number;
  sortBy?: string;
  direction?: string;
}

@Injectable({ providedIn: 'root' })
export class EmployeeService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/employees';

  page(query: EmployeeQuery): Observable<Page<Employee>> {
    let params = new HttpParams()
      .set('page', query.page)
      .set('size', query.size)
      .set('sortBy', query.sortBy ?? 'createdAt')
      .set('direction', query.direction ?? 'desc');
    if (query.q) {
      params = params.set('q', query.q);
    }
    if (query.departmentId) {
      params = params.set('departmentId', query.departmentId);
    }
    if (query.status) {
      params = params.set('status', query.status);
    }
    return this.http.get<Page<Employee>>(this.base, { params });
  }

  all(status?: string): Observable<Employee[]> {
    let params = new HttpParams();
    if (status) {
      params = params.set('status', status);
    }
    return this.http.get<Employee[]>(`${this.base}/all`, { params });
  }

  get(id: number): Observable<EmployeeDetail> {
    return this.http.get<EmployeeDetail>(`${this.base}/${id}`);
  }

  create(body: EmployeeRequest): Observable<Employee> {
    return this.http.post<Employee>(this.base, body);
  }

  update(id: number, body: EmployeeRequest): Observable<Employee> {
    return this.http.put<Employee>(`${this.base}/${id}`, body);
  }

  delete(id: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.base}/${id}`);
  }

  allowances(employeeId: number): Observable<Allowance[]> {
    return this.http.get<Allowance[]>(`${this.base}/${employeeId}/allowances`);
  }

  addAllowance(employeeId: number, body: { name: string; amount: number; type: AllowanceType }): Observable<Allowance> {
    return this.http.post<Allowance>(`${this.base}/${employeeId}/allowances`, body);
  }

  updateAllowance(employeeId: number, allowanceId: number,
                  body: { name: string; amount: number; type: AllowanceType }): Observable<Allowance> {
    return this.http.put<Allowance>(`${this.base}/${employeeId}/allowances/${allowanceId}`, body);
  }

  deleteAllowance(employeeId: number, allowanceId: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.base}/${employeeId}/allowances/${allowanceId}`);
  }

  deductions(employeeId: number): Observable<Deduction[]> {
    return this.http.get<Deduction[]>(`${this.base}/${employeeId}/deductions`);
  }

  addDeduction(employeeId: number, body: { name: string; amount: number }): Observable<Deduction> {
    return this.http.post<Deduction>(`${this.base}/${employeeId}/deductions`, body);
  }

  updateDeduction(employeeId: number, deductionId: number,
                  body: { name: string; amount: number }): Observable<Deduction> {
    return this.http.put<Deduction>(`${this.base}/${employeeId}/deductions/${deductionId}`, body);
  }

  deleteDeduction(employeeId: number, deductionId: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.base}/${employeeId}/deductions/${deductionId}`);
  }
}

@Injectable({ providedIn: 'root' })
export class DepartmentService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/departments';

  list(): Observable<Department[]> {
    return this.http.get<Department[]>(this.base);
  }

  create(body: { name: string; description?: string | null }): Observable<Department> {
    return this.http.post<Department>(this.base, body);
  }

  update(id: number, body: { name: string; description?: string | null }): Observable<Department> {
    return this.http.put<Department>(`${this.base}/${id}`, body);
  }

  delete(id: number): Observable<{ message: string }> {
    return this.http.delete<{ message: string }>(`${this.base}/${id}`);
  }
}
