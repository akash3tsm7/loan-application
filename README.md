# loan-application

Spring Boot service that manages loan applications and decides approval. It gets applicant data (age, income) from **user-service** over REST.

- **Port:** 8080
- **Database:** MySQL, `loan_application`
- **Depends on:** `user-service` running at `http://localhost:8081`
- **Stack:** Java 25, Spring Boot 4.2.0, Spring Web MVC, Spring Data JPA (Hibernate), Bean Validation, `RestClient`, MySQL

## Architecture

```
 client ──► loan-application (8080) ──REST──► user-service (8081)
                 │                                   │
           loan_application DB                 user_service_db
```

The project went through three stages (see git history):

1. Single app with User CRUD.
2. Modular monolith: `user` and `loan` as separate internal modules, with `LoanApprovalService` as a domain service.
3. User module extracted into the `user-service` microservice. `loan-application` now calls it through the `UserModuleApi` interface, implemented by `RestUserModuleApi`.

## Package layout

```
com.akash.loan_application
├── client       UserModuleApi (interface)
│   └── impl     RestUserModuleApi (REST client for user-service)
├── config       UserServiceRestClientConfig (base URL, timeouts)
├── controller   LoanController
├── domain       LoanApprovalService (domain service), ApplicantProfile, LoanApprovalDecision
├── dto          LoanRequestDTO, LoanResponseDTO, LoanEvaluationResponseDTO, UserProfile, ErrorResponse
├── entity       LoanApplication, LoanStatus, LoanType
├── exception    Loan/User exceptions, GlobalExceptionHandler
├── repository   LoanApplicationRepository
└── service      LoanService (interface)
    └── impl     LoanServiceImpl
```

## Run locally

**1. Start user-service first** (see its README).

**2. Create the database and user**

```sql
CREATE DATABASE loan_application;
CREATE USER 'loan_app'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON loan_application.* TO 'loan_app'@'localhost';
```

**3. Set the DB password**

```bash
# macOS / Linux
export DB_PASSWORD=your_password
# Windows PowerShell
$env:DB_PASSWORD="your_password"
```

**4. Start**

```bash
./mvnw spring-boot:run
```

The user-service address is configurable in `application.properties`:

```properties
user.service.base-url=http://localhost:8081
```

## API

Base path: `/api/loans`

| Method | Path | Description | Success |
|---|---|---|---|
| POST | `/api/loans` | Apply for a loan (status starts as `PENDING`) | 201 |
| GET | `/api/loans/{id}` | Get a loan by id | 200 |
| GET | `/api/loans/user/{userId}` | All loans of a user, newest first | 200 |
| POST | `/api/loans/{id}/evaluate` | Run approval rules, set `APPROVED` or `REJECTED` | 200 |

**Example flow**

```bash
# 1. create a user in user-service
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Akash","email":"akash@example.com","age":22,"monthlyIncome":50000}'

# 2. apply for a loan
curl -X POST http://localhost:8080/api/loans \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"loanAmount":500000,"loanType":"PERSONAL"}'

# 3. evaluate it
curl -X POST http://localhost:8080/api/loans/1/evaluate
```

`loanType` is one of `PERSONAL`, `HOME`, `EDUCATION`. `loanAmount` must be at least 1, with at most 13 integer digits and 2 decimals.

## Approval rules (`LoanApprovalService`)

A loan is rejected at the first rule that fails:

1. Applicant must be at least 18 years old.
2. Monthly income must be at least 15,000.
3. Loan amount must be greater than 0.
4. Loan amount must not exceed 20 times the monthly income.

Otherwise it is approved. These are illustrative rules for the exercise.

## Errors

Common body: `timestamp`, `status`, `message`.

| Status | When |
|---|---|
| 400 | validation failure, malformed JSON, bad enum or path value |
| 404 | loan not found, or user not found in user-service |
| 409 | loan already evaluated, concurrent update, data conflict |
| 503 | user-service is unreachable or timed out (2 s connect, 3 s read) |

## Design notes

- The call to user-service is made **outside** any database transaction, so a slow user-service cannot hold a DB connection.
- `LoanApplication` uses `@Version` (optimistic locking), so two simultaneous `evaluate` calls cannot both succeed.
- Loans store only `userId`, with no foreign key, because users live in another service.

More requests are in `http/loan-api.http`.
