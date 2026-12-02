# iRemember

Multi-tenant CRM backend built with Java 17 and Spring Boot. Companies manage their clients, client notes and financial transactions; every request is scoped to the company of the authenticated user.

## Features

- Company registration with an admin account; admins create employee accounts
- JWT authentication (stateless)
- Clients: CRUD, status tracking, assignment to a manager, pagination and sorting
- Client notes: one note per user per client
- Finance: income and expense transactions per client, company and client summaries (balance, totals, average, last transaction)
- Role-based access: a client can be modified by its manager or by a company admin
- Minimal web UI for manual testing, served at `/`

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Security, Validation) |
| Database | PostgreSQL 16, Flyway migrations |
| Auth | JWT (jjwt 0.13) |
| Build | Maven (wrapper included) |
| Local infrastructure | Docker Compose |
| Testing | JUnit 5, Mockito |

## Getting started

### Prerequisites

- JDK 17 or newer
- Docker with Docker Compose

### 1. Configure environment variables

Copy the example file and fill in the values:

```bash
cp .env.example .env
```

| Variable | Description |
|---|---|
| `POSTGRES_DB` | Database name |
| `POSTGRES_USER` | Database user |
| `POSTGRES_PASSWORD` | Database password |
| `JWT_SECRET` | Base64-encoded key of at least 32 bytes (256 bits) |

Generate a JWT secret:

```bash
openssl rand -base64 32
```

`.env` is read by Docker Compose. The application reads the same variables from the process environment, so they must also be set for the run configuration (for example, in IntelliJ IDEA: Run Configuration > Environment variables).

### 2. Start the database

```bash
docker compose up -d
```

PostgreSQL is exposed on `localhost:5433`.

### 3. Run the application

```bash
./mvnw spring-boot:run
```

On Windows use `mvnw.cmd spring-boot:run`. Flyway applies migrations on startup. The API is available at `http://localhost:8080`.

## Usage

All endpoints except registration and login require the header:

```
Authorization: Bearer <token>
```

Register a company (creates the company and its admin, returns a token):

```bash
curl -X POST http://localhost:8080/api/auth/register-company \
  -H "Content-Type: application/json" \
  -d '{"companyName":"Acme","companyEmail":"admin@acme.com","username":"admin","firstName":"John","lastName":"Doe","password":"secret123"}'
```

Create a client:

```bash
curl -X POST http://localhost:8080/api/clients \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"email":"client@mail.com","firstName":"Anna","lastName":"Smith","phone":"+380000000000"}'
```

## API overview

### Auth

| Method | Path | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register-company` | public | Register a company and its admin |
| POST | `/api/auth/login` | public | Log in, returns a JWT |
| POST | `/api/auth/register-user` | admin | Create an employee in the admin's company |

### Clients

| Method | Path | Description |
|---|---|---|
| GET | `/api/clients` | List company clients (paginated) |
| GET | `/api/clients/{id}` | Get a client |
| POST | `/api/clients` | Create a client; the current user becomes its manager |
| PUT | `/api/clients/{id}` | Partial update; `managerEmail` reassigns the manager |
| DELETE | `/api/clients/{id}` | Delete a client without transactions |

### Client notes

| Method | Path | Description |
|---|---|---|
| GET | `/api/clients/{clientId}/notes` | All notes for a client |
| POST | `/api/clients/{clientId}/notes` | Create the current user's note |
| PUT | `/api/clients/{clientId}/notes` | Update the current user's note |
| DELETE | `/api/clients/{clientId}/notes/{noteId}` | Delete a note (author or admin) |
| GET | `/api/notes/my` | All notes of the current user |

### Finance

| Method | Path | Description |
|---|---|---|
| GET | `/api/finance` | Company transactions (paginated) |
| GET | `/api/finance/{clientId}` | Client transactions (paginated) |
| POST | `/api/finance/{clientId}` | Create a transaction |
| PUT | `/api/finance/{clientId}/transaction/{transactionId}` | Update a transaction |
| DELETE | `/api/finance/{clientId}/transaction/{transactionId}` | Delete a transaction |
| GET | `/api/finance/summary` | Company summary |
| GET | `/api/finance/{clientId}/summary` | Client summary |

### Pagination and sorting

List endpoints accept `page` (default `0`), `size` (default `20`), `sortBy` (default `id`) and `direction` (`asc` or `desc`):

```
GET /api/clients?page=0&size=20&sortBy=lastName&direction=asc
```

## How it works

### Multi-tenancy

Each user belongs to exactly one company. The company is taken from the authenticated user, never from the request, and every repository query is scoped by it. A client, note or transaction of another company is reported as not found.

### Roles and permissions

| Role | Permissions |
|---|---|
| `ADMIN` | Full access to all company data; creates employees |
| `EMPLOYEE` | Reads company data; modifies only clients where they are the manager |

### Data model

```
companies 1 ── * app_users
companies 1 ── * clients * ── 1 app_users (manager)
clients   1 ── * client_note * ── 1 app_users (author)
clients   1 ── * transactions * ── 1 app_users (creator)
```

Schema changes are managed by Flyway migrations in `src/main/resources/db/migration`. Hibernate runs with `ddl-auto=validate`.

## Project structure

```
src/main/java/com/maloy/iremember
├── controllers     REST controllers
├── services        business logic and permission checks
├── repositories    Spring Data JPA repositories
├── entity          JPA entities
├── dto             request and response records
├── enums           statuses, transaction types, roles
├── exceptions      domain exceptions and global handler
└── security        Spring Security configuration and JWT
```

## Testing

```bash
./mvnw test
```

Unit tests use JUnit 5 and Mockito and need no database. `IRememberApplicationTests` starts the full application context and requires the database to be running.

## Roadmap

- Consistent error responses (404, 403, 400) for all domain exceptions
- Request validation with `@Valid`
- Integration tests with Testcontainers
- OpenAPI documentation
- Client tags and delivery tracking
