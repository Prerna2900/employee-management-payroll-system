import { HttpErrorResponse } from '@angular/common/http';
import { ApiError } from '../models/payroll.models';

export const MONTHS = [
  'January', 'February', 'March', 'April', 'May', 'June',
  'July', 'August', 'September', 'October', 'November', 'December'
];

export const MONTHS_SHORT = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

const AVATAR_TONES = [
  '#ede9fe', '#dbeafe', '#dcfce7', '#fef3c7', '#ffe4e6', '#cffafe', '#fae8ff', '#e0e7ff'
];

const AVATAR_TEXT = [
  '#5b21b6', '#1d4ed8', '#047857', '#b45309', '#be123c', '#0e7490', '#a21caf', '#4338ca'
];

export function monthName(month: number): string {
  return MONTHS[month - 1] ?? '';
}

export function initials(fullName: string | null | undefined): string {
  if (!fullName) {
    return 'NA';
  }
  return fullName
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map(part => part.charAt(0))
    .join('')
    .toUpperCase();
}

export function avatarTone(name: string | null | undefined): { background: string; color: string } {
  const value = name ?? '';
  let hash = 0;
  for (let index = 0; index < value.length; index++) {
    hash = value.charCodeAt(index) + ((hash << 5) - hash);
  }
  const index = Math.abs(hash) % AVATAR_TONES.length;
  return { background: AVATAR_TONES[index], color: AVATAR_TEXT[index] };
}

export function employmentStatusLabel(status: string): string {
  switch (status) {
    case 'ACTIVE':
      return 'Active';
    case 'ON_LEAVE':
      return 'On leave';
    case 'INACTIVE':
      return 'Inactive';
    case 'TERMINATED':
      return 'Terminated';
    default:
      return status;
  }
}

export function paymentStatusLabel(status: string): string {
  return status === 'PAID' ? 'Paid' : 'Pending';
}

export function compactMoney(value: number | null | undefined, symbol = '₹'): string {
  const amount = Number(value ?? 0);
  if (Math.abs(amount) >= 10000000) {
    return `${symbol}${(amount / 10000000).toFixed(2)}Cr`;
  }
  if (Math.abs(amount) >= 100000) {
    return `${symbol}${(amount / 100000).toFixed(2)}L`;
  }
  if (Math.abs(amount) >= 1000) {
    return `${symbol}${(amount / 1000).toFixed(1)}K`;
  }
  return `${symbol}${amount.toFixed(0)}`;
}

export function apiErrorMessage(error: unknown, fallback = 'Something went wrong. Please try again.'): string {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as ApiError | string | null;
    if (body && typeof body === 'object') {
      if (body.fieldErrors && Object.keys(body.fieldErrors).length > 0) {
        return Object.values(body.fieldErrors).join(' ');
      }
      if (body.message) {
        return body.message;
      }
    }
    if (typeof body === 'string' && body.trim()) {
      return body;
    }
    if (error.status === 0) {
      return 'Cannot reach the server. Make sure the Spring Boot backend is running on port 8080.';
    }
  }
  return fallback;
}

export function apiFieldErrors(error: unknown): Record<string, string> {
  if (error instanceof HttpErrorResponse) {
    const body = error.error as ApiError | null;
    if (body && typeof body === 'object' && body.fieldErrors) {
      return body.fieldErrors;
    }
  }
  return {};
}

export function downloadBlob(blob: Blob, filename: string): void {
  const url = URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = filename;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

export function toIsoDate(date: Date): string {
  const year = date.getFullYear();
  const month = `${date.getMonth() + 1}`.padStart(2, '0');
  const day = `${date.getDate()}`.padStart(2, '0');
  return `${year}-${month}-${day}`;
}

export function currentYear(): number {
  return new Date().getFullYear();
}

export function currentMonthName(): string {
  return new Date().toLocaleDateString('en-IN', { month: 'long', year: 'numeric' });
}

export function previousYears(count: number): number[] {
  const year = currentYear();
  return Array.from({ length: count }, (_, index) => year - index);
}
