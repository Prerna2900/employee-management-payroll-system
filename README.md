# PayrollPro — Employee Payroll Management System

A full-stack payroll and HR dashboard built with **Spring Boot 4**, **Angular 21** and **MySQL**.
It manages employees, departments, salary components, monthly payroll runs, payslips and reports
through a modern HR-style dashboard.

> The income tax rate in this app is a **configurable demo value**, not legal, financial or tax advice.

---

## 🚀 Live Demo

| Service | URL |
|---|---|
| **Frontend (app)** | https://illustrious-palmier-f9765b.netlify.app |
| **Backend API** | https://employee-management-payroll-system-production-abe4773b.up.railway.app |

> Deployed with the frontend on **Netlify** and the backend + MySQL on **Railway**. See [DEPLOY.md](DEPLOY.md) for the deployment steps.

---

## Table of contents

- [Live Demo](#-live-demo)
- [Features](#features)
- [Tech stack](#tech-stack)
- [Project structure](#project-structure)
- [Prerequisites](#prerequisites)
- [1. Set up MySQL](#1-set-up-mysql)
- [2. Run the backend](#2-run-the-backend)
- [3. Run the frontend](#3-run-the-frontend)
- [Production build](#production-build)
- [Demo data](#demo-data)
- [Payroll calculation rules](#payroll-calculation-rules)
- [REST API reference](#rest-api-reference)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

---

## Features

**Dashboard**
- Headcount, departments, monthly payroll cost and pending payments at a glance
- Payroll trend chart and headcount mix
- Upcoming pay day and recent activity

**Employees**
- Paginated, searchable employee list with department and status filters
- Profile cards and a detailed employee page
- Create / edit / delete employees
- Manage allowances and deductions (base salary structure)
- Automatic employee codes (`EMP-0001`, `EMP-0002`, …)

**Departments**
- Department cards with headcount and salary totals
- Create / edit / delete departments with duplicate-name protection

**Payroll**
- Generate payroll for one employee or the entire company
- Gross = Basic + Allowances + Bonuses
- Net = Gross − Total Deductions (including tax)
- Duplicate payroll per employee and month is blocked by a DB unique constraint
- Mark payroll as paid or pending, with payment date
- Salary structure is **snapshotted** at generation time, so history never changes

**Payslips**
- In-app payslip preview with company and employee details
- Earnings and deductions breakdown, gross, deductions and net pay
- Payment status and payment date
- **Print** support and **PDF download**

**Reports**
- Year selector with monthly payroll cost (gross vs net) chart
- Headcount-by-department doughnut chart
- Salary structure table with totals
- Pending payments report
- CSV export for every report

**Settings**
- Company profile (name, email, phone, address) used on payslips and PDFs
- Currency code and symbol
- Income tax rate and pay day
- Tax estimate preview

---

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Java 21 |
| Backend | Spring Boot 4.2.0 (Web MVC, Validation, Data JPA, Hibernate) |
| Database | MySQL 8+ (tested on MySQL 9) |
| PDF | OpenPDF 2.4.1 (server-side rendering) |
| Build | Maven Wrapper (`mvnw`) |
| Frontend | Angular 21, TypeScript, standalone components + signals |
| UI | Bootstrap 5, Bootstrap Icons, custom SCSS design system, Inter font |
| Charts | Chart.js |
| HTTP | Angular `HttpClient` with a dev proxy to `/api` |

---

## Project structure

```
Default Project/
├─ pom.xml                         # Spring Boot backend (root)
├─ mvnw / mvnw.cmd / .mvn/         # Maven wrapper
├─ src/main/java/com/employee/employee_managment/
│  ├─ config/                      # CORS, demo data seeder
│  ├─ controller/                  # REST controllers
│  ├─ dto/                         # Request/response records
│  ├─ entity/                      # JPA entities and enums
│  ├─ exception/                   # Global error handling
│  ├─ mapper/                      # DTO <-> entity mapping
│  ├─ repository/                  # Spring Data repositories
│  └─ service/                     # Business logic, payroll + PDF
├─ src/main/resources/application.properties
└─ frontend/                       # Angular app
   ├─ proxy.conf.json              # /api -> http://localhost:8080
   └─ src/app/
      ├─ core/                     # models, services, pipes, utils
      ├─ shared/components/        # sidebar, topbar, toast, chart, cards…
      └─ features/                 # dashboard, employees, departments,
                                   # payroll, payslips, reports, settings
```

---

## Prerequisites

Install these first:

- **JDK 21** (`java -version` should report 21)
- **Node.js 20+** and npm (tested on Node 24 / npm 11)
- **MySQL 8+** running on `localhost:3306`
- **Angular CLI** is optional — the frontend uses local npm scripts / `npx`

---

## 1. Set up MySQL

Open a MySQL client as an admin user and run:

```sql
CREATE DATABASE IF NOT EXISTS employee_payroll
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'payroll_user'@'localhost'
  IDENTIFIED BY 'Payroll@12345';

GRANT ALL PRIVILEGES ON employee_payroll.* TO 'payroll_user'@'localhost';
FLUSH PRIVILEGES;
```

Hibernate creates/updates the tables automatically (`ddl-auto=update`).

If you prefer different credentials, edit `src/main/resources/application.properties`.

---

## 2. Run the backend

From the project root (Windows):

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

The API starts at **http://localhost:8080**.
On the first run the demo seeder creates sample data (see [Demo data](#demo-data)).

Quick check:

```powershell
Invoke-RestMethod http://localhost:8080/api/dashboard/summary
```

Or open: <http://localhost:8080/api/employees?page=0&size=5>

---

## 3. Run the frontend

In a second terminal:

```powershell
cd frontend
npm install
npm start
```

Open **http://localhost:4200**.

`npm start` uses `proxy.conf.json`, so frontend requests to `/api` are forwarded to the
backend on port 8080. Keep the backend running while you use the app.

> If you prefer `ng serve`, make sure it uses the same proxy
> (`ng serve --proxy-config proxy.conf.json`). The `npm start` script is already configured.

---

## Production build

Backend:

```powershell
.\mvnw.cmd clean package
java -jar target/employee-managment-0.0.1-SNAPSHOT.jar
```

Frontend:

```powershell
cd frontend
npm run build
```

The production bundle is written to `frontend/dist/frontend`.

To serve the built frontend from a web server, point `/api` at the backend URL
(or use the included proxy during development only).

---

## Demo data

When `app.demo-data.enabled=true` (default) and the database has **no employees**, the seeder creates:

- 1 company settings row
- 6 departments
- 12 employees (11 active, 1 inactive) with allowances and deductions
- 6 months of payroll history for active employees
- A mix of paid and pending payslips

Seeding is skipped on later runs because employees already exist.

To start empty, set in `application.properties`:

```properties
app.demo-data.enabled=false
```

…and drop/recreate the database, or delete the rows, before restarting.

---

## Payroll calculation rules

For every generated payroll record:

```
Gross salary = Basic salary + Allowances + Bonuses
Total deductions = Income tax + Other deductions
Net salary = Gross salary − Total deductions
Income tax = Gross salary × (configured tax rate / 100)
```

- Allowances, bonuses and deductions are stored per employee.
- When payroll is generated, the employee's current salary structure is **copied into the payroll record**.
  Changing an employee's salary later does **not** change past payslips.
- The same employee cannot have two payroll records for the same month/year
  (enforced by a unique database constraint `uk_payroll_employee_period`).
- The configured tax rate is a simple demo calculation. Always consult a qualified
  professional for real payroll tax.

---

## REST API reference

All endpoints are under `/api`.

### Dashboard

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/dashboard/summary` | Headcount, departments, monthly payroll, pending counts |
| GET | `/dashboard/payroll-statistics` | Payroll chart data |

### Employees

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/employees?page=&size=&q=&departmentId=&status=` | Paginated / filtered employees |
| GET | `/employees/all` | All employees (dropdowns) |
| GET | `/employees/{id}` | Single employee with salary components |
| POST | `/employees` | Create employee |
| PUT | `/employees/{id}` | Update employee |
| DELETE | `/employees/{id}` | Delete employee |

### Departments

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/departments` | List departments |
| GET | `/departments/{id}` | Single department |
| POST | `/departments` | Create department |
| PUT | `/departments/{id}` | Update department |
| DELETE | `/departments/{id}` | Delete department |

### Salary components

| Method | Endpoint | Description |
| --- | --- | --- |
| GET/POST | `/employees/{employeeId}/allowances` | List / add allowances |
| PUT/DELETE | `/employees/{employeeId}/allowances/{allowanceId}` | Update / delete allowance |
| GET/POST | `/employees/{employeeId}/deductions` | List / add deductions |
| PUT/DELETE | `/employees/{employeeId}/deductions/{deductionId}` | Update / delete deduction |

### Payroll

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/payroll?page=&size=&month=&year=&status=&departmentId=&employeeId=&q=` | Paginated payroll |
| GET | `/payroll/{id}` | Single payroll record |
| GET | `/payroll/employee/{employeeId}` | Payroll history for an employee |
| GET | `/payroll/monthly?month=&year=` | Payroll for a period |
| POST | `/payroll/generate` | Generate for one employee `{ employeeId, month, year }` |
| POST | `/payroll/generate-all` | Generate for all active employees `{ month, year }` |
| PUT | `/payroll/{id}/status` | Update status `{ status: "PAID" \| "PENDING", paymentDate? }` |
| DELETE | `/payroll/{id}` | Delete payroll |
| GET | `/payroll/{id}/payslip` | Payslip data for preview |
| GET | `/payroll/{id}/payslip/pdf` | Download payslip as PDF |

### Reports

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/reports/monthly-expenses?year=` | Monthly gross/net/expense totals |
| GET | `/reports/department-distribution` | Headcount per department |
| GET | `/reports/salary-summary` | Current salary structure per employee |
| GET | `/reports/pending-payments` | All unpaid payroll records |

### Settings

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/settings` | Company profile, currency, tax rate, pay day |
| PUT | `/settings` | Update settings |

---

## Configuration

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employee_payroll
spring.datasource.username=payroll_user
spring.datasource.password=Payroll@12345

spring.jpa.hibernate.ddl-auto=update
spring.jpa.open-in-view=false

app.cors.allowed-origins=http://localhost:4200
app.demo-data.enabled=true

server.port=8080
```

- **CORS**: add more origins as a comma-separated list if the frontend runs elsewhere.
- **Ports**: change `server.port` if 8080 is taken; update `frontend/proxy.conf.json` to match.
- **Open-in-view** is disabled, so all lazy loading happens inside transactional service methods.

---

## Troubleshooting

**Backend fails to start — `Access denied for user 'payroll_user'`**
Re-run the MySQL setup in [step 1](#1-set-up-mysql), or update the credentials in
`application.properties`.

**`Communications link failure` / connection refused**
Make sure the MySQL service is running on `localhost:3306`.

**Frontend shows network / 404 errors**
- Confirm the backend is running on port 8080.
- Start the frontend with `npm start` (not a bare static server) so the `/api` proxy is active.
- Check `frontend/proxy.conf.json`.

**Charts are blank**
Chart.js needs a sized container. If you restyle panels, keep an explicit height on `.chart-body`.

**Payslip PDF shows a currency code instead of the symbol**
Standard PDF fonts cannot render some currency symbols (e.g. `₹`). The PDF uses the ISO
currency code (e.g. `INR`) for portability. Change the code/symbol in **Settings**.

**“Payroll already exists” when generating**
That employee already has payroll for the selected month. Pick another period or edit the
existing record. This is intentional duplicate protection.

**Port 4200 already in use**
Run `npm start -- --port 4300`, then add `http://localhost:4300` to
`app.cors.allowed-origins` and update the proxy target if needed.

---

## Notes

- No login/authentication is included by design — the app opens directly to the dashboard.
- All monetary values are stored as `DECIMAL`, formatted in the UI with the configured currency.
- This project is intended for learning/demo purposes; the tax logic is simplified and is not
  legal, financial or tax advice.
