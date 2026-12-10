# Employee Leave Management System

A REST API for managing employee leave in a company. Employees apply for leave, managers approve or reject it, and HR sets up employees, leave types and yearly balances. Built with **Spring Boot** and **MySQL**.

## Features

- Employee management with a manager hierarchy (a manager is also an employee)
- Configurable leave types (Casual, Sick, Earned and so on) with yearly quotas
- Yearly leave balance per employee, per leave type
- Leave balances are created automatically when an employee or a leave type is added
- Apply for leave with date, balance and overlap checks
- Approve, reject and cancel leave with role-based business rules
- Balance is deducted only when leave is approved, inside a transaction
- Clean and consistent error responses (404, 400, 409, 403)
- Request and response DTOs, so entities are never exposed
- Interactive API documentation with Swagger UI
- Scheduled job that creates leave balances for the new year

## Tech Stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.1.1 (Web, Data JPA, Validation) |
| Database | MySQL |
| ORM | Hibernate / JPA |
| Build tool | Maven |
| API docs | springdoc OpenAPI (Swagger UI) |
| Others | Lombok |

## Architecture

The project follows a layered design. Each layer has one job.

```
Client (Swagger / Postman)
        |
   Controller   -> reads the request, validates it, returns the response
        |
    Service     -> business rules and transactions
        |
   Repository   -> database access (Spring Data JPA)
        |
      MySQL
```

## Database Design

```mermaid
erDiagram
    EMPLOYEES {
        bigint id PK
        varchar name
        varchar email UK
        varchar role
        varchar department
        bigint manager_id FK
    }
    LEAVE_TYPES {
        bigint id PK
        varchar name UK
        int yearly_days
    }
    LEAVE_BALANCES {
        bigint id PK
        bigint employee_id FK
        bigint leave_type_id FK
        int leave_year
        int total_days
        int used_days
    }
    LEAVE_REQUESTS {
        bigint id PK
        bigint employee_id FK
        bigint leave_type_id FK
        date from_date
        date to_date
        int total_days
        varchar status
        bigint reviewed_by FK
    }
    EMPLOYEES ||--o{ EMPLOYEES : "manages"
    EMPLOYEES ||--o{ LEAVE_BALANCES : "has"
    LEAVE_TYPES ||--o{ LEAVE_BALANCES : "defines"
    EMPLOYEES ||--o{ LEAVE_REQUESTS : "applies"
    LEAVE_TYPES ||--o{ LEAVE_REQUESTS : "is of"
    EMPLOYEES ||--o{ LEAVE_REQUESTS : "reviews"
```

- `employees`: people, their role (`EMPLOYEE`, `MANAGER`, `HR`) and who they report to
- `leave_types`: the policy, for example CASUAL with 12 days a year
- `leave_balances`: each person's allowance for one type in one year (unique per employee, type and year)
- `leave_requests`: every application and its status (`PENDING`, `APPROVED`, `REJECTED`, `CANCELLED`)

Remaining days are calculated (`total_days - used_days`), never stored.

## Business Rules

**Applying for leave**
- The to date cannot be before the from date
- Past dates are not allowed
- A request cannot span two calendar years
- Days are counted including both the first and last date
- The requested days must not exceed the remaining balance
- Dates cannot overlap another `PENDING` or `APPROVED` leave of the same employee
- A new request is saved as `PENDING`, and no balance is deducted yet

**Approving, rejecting and cancelling**
- Only `PENDING` requests can be changed
- If the employee has a manager, only that manager can review the request
- If the employee has no manager, only an HR user can review it
- Nobody can review their own leave
- Approval checks the balance again, then deducts the days and updates the status in one transaction
- A rejection needs a comment and does not change the balance
- Only the employee who applied can cancel, and only while the request is `PENDING`

## API Endpoints

| Method | URL | Description |
|---|---|---|
| POST | `/api/employees` | Add an employee |
| GET | `/api/employees` | List all employees |
| GET | `/api/employees/{id}` | Get one employee |
| GET | `/api/employees/manager/{managerId}` | List a manager's team |
| POST | `/api/leave-types` | Add a leave type |
| GET | `/api/leave-types` | List leave types |
| POST | `/api/balances/assign?employeeId=&leaveTypeId=&year=` | Assign a balance manually |
| GET | `/api/balances/employee/{employeeId}?year=` | View an employee's balances |
| POST | `/api/leaves/apply` | Apply for leave |
| GET | `/api/leaves/employee/{employeeId}` | Leave history of an employee |
| GET | `/api/leaves/pending/manager/{managerId}` | Pending requests of a manager's team |
| GET | `/api/leaves/pending/hr` | Pending requests that HR must review |
| PUT | `/api/leaves/{id}/approve` | Approve a request |
| PUT | `/api/leaves/{id}/reject` | Reject a request |
| PUT | `/api/leaves/{id}/cancel?employeeId=` | Cancel a pending request |

### Example: apply for leave

`POST /api/leaves/apply`

```json
{
  "employeeId": 3,
  "leaveTypeId": 1,
  "fromDate": "2026-12-21",
  "toDate": "2026-12-23",
  "reason": "Family function"
}
```

Response `201 Created`

```json
{
  "id": 1,
  "employeeId": 3,
  "employeeName": "Suresh",
  "leaveType": "CASUAL",
  "fromDate": "2026-12-21",
  "toDate": "2026-12-23",
  "totalDays": 3,
  "reason": "Family function",
  "status": "PENDING",
  "appliedOn": "2026-12-10T10:15:30.123",
  "reviewedBy": null,
  "managerComment": null
}
```

### Example: approve

`PUT /api/leaves/1/approve`

```json
{
  "approverId": 1,
  "comment": "Enjoy your leave"
}
```

## Error Handling

All errors use one format and the right status code.

| Code | When |
|---|---|
| 400 Bad Request | invalid input, bad dates, not enough balance, missing comment |
| 403 Forbidden | the person is not allowed to review or cancel this leave |
| 404 Not Found | employee, leave type, balance or request does not exist |
| 409 Conflict | duplicate email, overlapping dates, request already reviewed |
| 500 Internal Server Error | unexpected error (details are logged, not shown) |

```json
{
  "timestamp": "2026-12-10T10:15:30.123",
  "status": 409,
  "error": "Conflict",
  "message": "You already have leave in these dates",
  "path": "/api/leaves/apply"
}
```

## Getting Started

### Prerequisites

- Java 25 (or the version set in `pom.xml`)
- MySQL 8 or later
- Maven (the Maven wrapper is included)

### Run the project

1. Clone the repository

   ```bash
   git clone https://github.com/<your-username>/leave-management-system.git
   cd leave-management-system
   ```

2. Create the database

   ```sql
   CREATE DATABASE leave_management;
   ```

3. Set your database credentials as environment variables

   ```bash
   # Windows (PowerShell)
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_password"

   # Linux / macOS
   export DB_USERNAME=root
   export DB_PASSWORD=your_password
   ```

4. Start the application

   ```bash
   ./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
   ```

   Tables are created automatically on the first run.

5. Open Swagger UI

   ```
   http://localhost:8080/swagger-ui/index.html
   ```

### Suggested first steps in Swagger

1. Add an HR user, a manager, and an employee under that manager (`POST /api/employees`)
2. Add leave types such as CASUAL (12 days) and SICK (10 days) (`POST /api/leave-types`)
3. Add one more employee. Their balances are created automatically (`GET /api/balances/employee/{id}?year=2026`)
4. Apply for leave, then approve it as the manager and check the balance again

## Project Structure

```
src/main/java/com/project/LeaveManagement
├── Config          OpenAPI configuration
├── Controller      REST controllers
├── DTO             request and response objects
├── Exceptions      custom exceptions and global handler
├── Model           JPA entities and enums
├── Repository      Spring Data JPA repositories
├── Scheduler       yearly balance job
└── Service         business logic
```

## Design Decisions

- **DTOs for input and output**, so a user can never set fields like `status` or `totalDays`
- **One employees table** with a self-reference for the manager, because managers also take leave
- **Leave types stored in a table**, so HR can add new types without a code change
- **Balance checked at apply and at approval**, so many pending requests cannot overspend the balance
- **`@Transactional` on approval**, so the balance and the status change together or not at all
- **Calculated remaining days**, so there are never three numbers to keep in sync

## Known Limitations and Future Improvements

- [ ] Authentication and role-based access with Spring Security and JWT (currently the approver and employee ids are sent in the request)
- [ ] Unit and integration tests
- [ ] Skip weekends and public holidays when counting leave days
- [ ] Prorated leave for people who join during the year
- [ ] Half-day leave
- [ ] Email notification on approval or rejection
- [ ] Docker setup

## Author

**Mohamed Harith Aslam**
Final-year Computer Science and Engineering student, looking for Java Software Developer opportunities.

[GitHub](https://github.com/<your-username>) | [LinkedIn](https://www.linkedin.com/in/<your-profile>)