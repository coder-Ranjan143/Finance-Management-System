# Finance Data Processing and Access Control Backend

Spring Boot backend for a finance dashboard assessment. It covers user and role management, financial record CRUD, dashboard summary APIs, validation, and backend-enforced access control.

## Stack

- Java 17
- Spring Boot 4
- Spring MVC
- Spring Data JPA
- MySQL
- MockMvc tests

## Design Notes

- Persistence uses MySQL and expects a local database named `fmsdb`.
- Authentication is intentionally simplified for the assignment: every request sends an `X-User-Id` header, and the backend loads that user and enforces role checks server-side.
- Roles:
  - `VIEWER`: read-only access to records and dashboard summaries
  - `ANALYST`: same read access as viewer, intended for insight consumption
  - `ADMIN`: full access to records and users
- Inactive users are denied access even if their role would normally allow the action.
- Validation errors and domain errors return structured `ProblemDetail` responses with appropriate HTTP status codes.

## API Overview

All application endpoints require the `X-User-Id` header.

### Users

- `GET /api/users` - admin only
- `GET /api/users/{id}` - admin only
- `POST /api/users` - admin only
- `PUT /api/users/{id}` - admin only
- `DELETE /api/users/{id}` - admin only

Example request:

```http
POST /api/users
X-User-Id: 1
Content-Type: application/json

{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "role": "ANALYST",
  "status": "ACTIVE"
}
```

### Financial Records

- `GET /api/records`
- `GET /api/records/{id}`
- `POST /api/records` - admin only
- `PUT /api/records/{id}` - admin only
- `DELETE /api/records/{id}` - admin only

Supported filters on `GET /api/records`:

- `type=INCOME|EXPENSE`
- `category=Food`
- `from=2026-03-01`
- `to=2026-03-31`

Example create request:

```http
POST /api/records
X-User-Id: 1
Content-Type: application/json

{
  "amount": 250.75,
  "type": "EXPENSE",
  "category": "Travel",
  "entryDate": "2026-03-24",
  "notes": "Airport taxi"
}
```

### Dashboard

- `GET /api/dashboard/summary`

Returns:

- total income
- total expenses
- net balance
- category-wise totals
- recent activity
- monthly trends

## Local Run

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The API will start on `http://localhost:8080`.

Make sure MySQL is running and the configured database exists before starting the app.

## Testing

```bash
./mvnw test
```

The test suite covers:

- admin-only user creation
- blocked write access for viewers
- analyst access to dashboard summaries
- validation on invalid filter ranges
- inactive user denial

## Assumptions and Tradeoffs

- Mock authentication was chosen over full token auth to keep the assignment focused on backend architecture and authorization behavior.
- Records are hard deleted for simplicity.
- Pagination and search are not included, but the current controller/service structure leaves room to add them cleanly.
- Summary calculations are done in the service layer for readability; this is appropriate for the scope of the assignment and current dataset size.
