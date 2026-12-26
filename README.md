# Employee Leave Tracker

A Spring Boot REST API for managing employee leave requests across multiple companies, with automatic eligibility rules and working-day calculations that account for each company's own weekend schedule and holidays.

![Java 21](https://img.shields.io/badge/Java_21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat-square&logo=spring&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat-square&logo=apachemaven&logoColor=white)

## What it does

- Employees can request leave (Scheduled Annual, Casual, Maternity, or Military), and the system automatically shows/hides leave types based on their gender, marital status, and military status.
- When a leave request is submitted, the system calculates the actual **working days** consumed — excluding weekends and holidays — using each company's own configuration (e.g. one company's weekend might be Friday/Saturday, another's might be Thursday only, or Sunday only).
- Requests that would exceed the employee's remaining balance are automatically rejected with a clear reason; approved requests deduct from the balance.

## Tech stack

- Java 21, Spring Boot 4
- Spring Data JPA (Hibernate) for entity persistence
- MySQL 8
- A custom MySQL function (`fn_working_days`) for company-specific working-day calculations
- Maven

## Project structure

```
src/main/java/.../employeeleavetracker/
├── controller/   → REST endpoints (HTTP in/out only)
├── service/      → business rules (eligibility, balance checks, rejections)
├── repository/   → database access (Spring Data JPA)
├── entity/       → JPA entities, mirror the database tables
└── dto/          → API response shapes

seed/             → SQL scripts to populate test data
sql/              → fn_working_days function definition
requests.http     → ready-to-run API test requests (IntelliJ HTTP client)
```

## Architecture

```
HTTP request
      ↓
Controller   (routing only — no business logic)
      ↓
Service      (eligibility rules, balance checks, approve/reject decisions)
      ↓
Repository   (talks to the database)
      ↓
MySQL        (tables + fn_working_days function)
```

Each layer only knows about the layer directly below it. Business rules live exclusively in `LeaveRequestService` — controllers and repositories never contain decision logic.

## Business rules

| Leave Type | Max Days | Restriction |
|---|---|---|
| Scheduled Annual Leave | 14 | None |
| Casual Leave | 7 | None |
| Maternity Leave | 90 | Female, and must be married |
| Military Leave | 30 | Male, and must have a military status on file |

Working days are calculated by excluding:
- The requesting employee's company's configured weekend day(s)
- Any holiday configured for that company on that date

A request is rejected (HTTP 400) if:
- The employee or leave type doesn't exist
- The end date is before the start date
- The employee isn't eligible for that leave type
- The calculated working days exceed the employee's remaining balance
- No balance record exists for that employee/type/year

Approved requests (HTTP 200) save a new `leave_request` row and deduct the working days from `leave_balance.total_days` — both changes happen atomically (`@Transactional`), so a rejected request never partially modifies the database.

## Setup

### 1. Database

Create the schema and seed data:

```bash
mysql -u root -p -e "CREATE DATABASE leave_management;"
mysql -u root -p leave_management < seed/leaveTypeSeed.sql
mysql -u root -p leave_management < seed/WeekendSeed.sql
mysql -u root -p leave_management < seed/EmployeeSeed.sql
mysql -u root -p leave_management < sql/functions_and_views.sql
```

### 2. Configure datasource (optional)

By default, `application.properties` connects to `localhost:3306` as `root` with a fallback password. To override the password without editing the file:

```bash
export DB_PASSWORD=your_mysql_password
```

### 3. Run

```bash
./mvnw spring-boot:run
```

The app starts on `http://localhost:8080`.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/employees` | List all employees |
| `GET` | `/api/leave-requests/available-types/{employeeId}` | Leave types this employee is eligible for, with remaining balance |
| `POST` | `/api/leave-requests` | Submit a leave request |

### Examples

**Check available leave types:**
```
GET /api/leave-requests/available-types/1
```

**Submit a leave request:**
```
POST /api/leave-requests?employeeId=1&leaveTypeId=1&startDate=2026-09-01&endDate=2026-09-10
```

Returns the saved request on success (200), or a plain-text rejection reason on failure (400) — e.g.
`"Requested 8 working day(s), but only 7 remaining for 'Casual Leave'"`.

## Testing

Open `requests.http` in IntelliJ (or any HTTP client that supports `.http` files) and run the sample requests directly — no Postman setup required. It includes both approval and rejection test cases.

## Notes

- `fn_working_days(company_id, start_date, end_date)` is the only SQL-side logic in this project; it loops day-by-day and excludes each day that matches the company's `week_end_day` or `holiday` records. Everything else (eligibility, balance checks) is implemented in Java for testability and clarity.
- Leave balances are tracked as a single running total per employee/leave-type/year (`leave_balance.total_days`), decremented on each approved request. Historical detail of individual requests is available separately via the `leave_request` table.