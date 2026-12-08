export type EmploymentStatus = 'ACTIVE' | 'ON_LEAVE' | 'INACTIVE' | 'TERMINATED';
export type PaymentStatus = 'PENDING' | 'PAID';
export type AllowanceType = 'ALLOWANCE' | 'BONUS';

export interface Department {
  id: number;
  name: string;
  description?: string | null;
  employeeCount: number;
  createdAt: string;
}

export interface Employee {
  id: number;
  employeeCode: string;
  firstName: string;
  lastName: string;
  fullName: string;
  email: string;
  phone?: string | null;
  address?: string | null;
  departmentId: number;
  departmentName: string;
  designation: string;
  joiningDate: string;
  basicSalary: number;
  employmentStatus: EmploymentStatus;
  createdAt: string;
}

export interface EmployeeDetail extends Employee {
  allowances: Allowance[];
  deductions: Deduction[];
  totalAllowances: number;
  totalBonuses: number;
  totalDeductions: number;
  payrollCount: number;
  lastNetSalary?: number | null;
}

export interface Allowance {
  id: number;
  employeeId: number;
  name: string;
  amount: number;
  type: AllowanceType;
}

export interface Deduction {
  id: number;
  employeeId: number;
  name: string;
  amount: number;
}

export interface Payroll {
  id: number;
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  departmentName: string;
  designation: string;
  payMonth: number;
  payYear: number;
  monthLabel: string;
  basicSalary: number;
  totalAllowances: number;
  totalBonuses: number;
  taxAmount: number;
  totalDeductions: number;
  grossSalary: number;
  netSalary: number;
  paymentStatus: PaymentStatus;
  paymentDate?: string | null;
  generatedAt: string;
  notes?: string | null;
}

export interface Payslip {
  companyName: string;
  companyEmail?: string | null;
  companyPhone?: string | null;
  companyAddress?: string | null;
  currencyCode: string;
  currencySymbol: string;
  payrollId: number;
  employeeCode: string;
  employeeName: string;
  designation: string;
  departmentName: string;
  joiningDate: string;
  payMonth: number;
  payYear: number;
  monthLabel: string;
  basicSalary: number;
  allowances: Allowance[];
  deductions: Deduction[];
  totalAllowances: number;
  totalBonuses: number;
  taxAmount: number;
  totalDeductions: number;
  grossSalary: number;
  netSalary: number;
  paymentStatus: PaymentStatus;
  paymentDate?: string | null;
  generatedAt: string;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
  first: boolean;
  last: boolean;
  empty: boolean;
  numberOfElements: number;
}

export interface DepartmentStat {
  id: number;
  name: string;
  employeeCount: number;
}

export interface MonthlyExpensePoint {
  month: number;
  year: number;
  label: string;
  gross: number;
  net: number;
  payrollCount: number;
}

export interface AnnualExpenseReport {
  year: number;
  months: MonthlyExpensePoint[];
  totalGross: number;
  totalNet: number;
  payrollCount: number;
}

export interface DashboardSummary {
  totalEmployees: number;
  activeEmployees: number;
  totalDepartments: number;
  monthlyPayrollExpense: number;
  currentMonth: number;
  currentYear: number;
  pendingPaymentsCount: number;
  pendingPaymentsAmount: number;
  paidPayrollsCount: number;
  paidThisMonthAmount: number;
  newJoinersThisMonth: number;
  departmentDistribution: DepartmentStat[];
  monthlyExpenses: MonthlyExpensePoint[];
  recentEmployees: Employee[];
  recentPayrolls: Payroll[];
}

export interface SalarySummaryRow {
  employeeId: number;
  employeeCode: string;
  employeeName: string;
  departmentName: string;
  designation: string;
  basicSalary: number;
  allowances: number;
  bonuses: number;
  deductions: number;
  grossSalary: number;
  netSalary: number;
}

export interface Settings {
  id?: number;
  companyName: string;
  companyEmail?: string | null;
  companyPhone?: string | null;
  companyAddress?: string | null;
  currencyCode: string;
  currencySymbol: string;
  taxRate: number;
  payDay: number;
}

export interface PayrollGenerationResult {
  generated: number;
  skipped: number;
  skippedEmployees: string[];
  payrolls: Payroll[];
}

export interface ApiError {
  timestamp: string;
  status: number;
  error: string;
  message: string;
  path: string;
  fieldErrors?: Record<string, string> | null;
}

export interface EmployeeRequest {
  firstName: string;
  lastName: string;
  email: string;
  phone?: string | null;
  address?: string | null;
  departmentId: number;
  designation: string;
  joiningDate: string;
  basicSalary: number;
  employmentStatus: EmploymentStatus;
}
