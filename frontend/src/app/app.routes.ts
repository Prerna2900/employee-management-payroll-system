import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    title: 'Dashboard | PayrollPro',
    data: { title: 'Dashboard' },
    loadComponent: () => import('./features/dashboard/dashboard.component').then(m => m.DashboardComponent)
  },
  {
    path: 'employees',
    title: 'Employees | PayrollPro',
    data: { title: 'Employees' },
    loadComponent: () => import('./features/employees/employee-list/employee-list.component')
      .then(m => m.EmployeeListComponent)
  },
  {
    path: 'employees/:id',
    title: 'Employee details | PayrollPro',
    data: { title: 'Employee details' },
    loadComponent: () => import('./features/employees/employee-detail/employee-detail.component')
      .then(m => m.EmployeeDetailComponent)
  },
  {
    path: 'departments',
    title: 'Departments | PayrollPro',
    data: { title: 'Departments' },
    loadComponent: () => import('./features/departments/departments.component').then(m => m.DepartmentsComponent)
  },
  {
    path: 'payroll',
    title: 'Payroll | PayrollPro',
    data: { title: 'Payroll' },
    loadComponent: () => import('./features/payroll/payroll.component').then(m => m.PayrollComponent)
  },
  {
    path: 'payslips',
    title: 'Payslips | PayrollPro',
    data: { title: 'Payslips' },
    loadComponent: () => import('./features/payslips/payslips.component').then(m => m.PayslipsComponent)
  },
  {
    path: 'reports',
    title: 'Reports | PayrollPro',
    data: { title: 'Reports' },
    loadComponent: () => import('./features/reports/reports.component').then(m => m.ReportsComponent)
  },
  {
    path: 'settings',
    title: 'Settings | PayrollPro',
    data: { title: 'Settings' },
    loadComponent: () => import('./features/settings/settings.component').then(m => m.SettingsComponent)
  },
  { path: '**', redirectTo: '' }
];
