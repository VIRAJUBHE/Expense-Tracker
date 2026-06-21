# Expense Tracker & Budget Planner

A professional full-stack portfolio project for tracking income, expenses, budgets, recurring transactions, and spending analytics. The codebase is intentionally structured like a real entry-level Java/Angular project: layered Spring Boot APIs, DTOs, validation, JWT security, Angular standalone components, route guards, Docker Compose, and CI.

## Features

- User registration and login with BCrypt password hashing and stateless JWT authentication
- User-scoped categories with seeded global defaults such as Food, Rent, Salary, Travel, and Utilities
- Transaction CRUD with date range, category, type filters, and pagination
- Monthly category budgets with spend, remaining balance, and percentage-used calculations
- Recurring transaction rules with a daily scheduled job that generates real transactions
- Analytics dashboard with spend-by-category and income-vs-expense trend charts
- Docker Compose setup for MySQL, Spring Boot backend, and Angular frontend
- GitHub Actions CI for backend tests/package and frontend build

## Tech Stack

| Layer | Technology |
| --- | --- |
| Frontend | Angular standalone components, TypeScript, Reactive Forms, Angular Router, SCSS, Chart.js |
| Backend | Java 17, Spring Boot 3.3, Spring Security, Spring Data JPA, Jakarta Validation, JUnit, Mockito |
| Database | MySQL 8 |
| DevOps | Docker, Docker Compose, GitHub Actions |

## Architecture

```text
expense-tracker-backend/
  controller -> service -> repository -> entity
  DTOs for all request/response payloads
  Global exception handler for consistent JSON errors
  JWT filter + SecurityFilterChain for stateless auth

expense-tracker-frontend/
  core/        guards, interceptors, API services, layout
  features/    auth, dashboard, transactions, categories, budgets, recurring
  shared/      typed models used across features
```

All primary keys use `Integer`/MySQL `INT` identity columns, not `BIGINT`.

## Run Locally

### Prerequisites

- Java 17
- Node.js 22 or compatible current LTS
- MySQL 8
- Docker Desktop, optional but recommended

### Backend

```bash
cd expense-tracker-backend
./mvnw test
./mvnw spring-boot:run
```

The backend reads configuration from environment variables, with local defaults in `application.properties`:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `JWT_EXPIRATION_MS`
- `CORS_ALLOWED_ORIGINS`

### Frontend

```bash
cd expense-tracker-frontend
npm ci
npm start
```

Angular runs at `http://localhost:4200` and expects the API at `http://localhost:8080/api`.

## Docker Compose

Copy the example environment file if you want to customize credentials:

```bash
cp .env.example .env
```

Start the full local stack:

```bash
docker compose up --build
```

Services:

- Frontend: `http://localhost:4200`
- Backend: `http://localhost:8080`
- MySQL: `localhost:3306`

MySQL data is persisted in the named Docker volume `mysql-data`.

## API Endpoints

Auth:

- `POST /api/auth/register`
- `POST /api/auth/login`

Categories:

- `GET /api/categories`
- `POST /api/categories`
- `PUT /api/categories/{categoryId}`
- `DELETE /api/categories/{categoryId}`

Transactions:

- `GET /api/transactions?fromDate=&toDate=&categoryId=&type=&page=&size=`
- `POST /api/transactions`
- `PUT /api/transactions/{transactionId}`
- `DELETE /api/transactions/{transactionId}`

Budgets:

- `POST /api/budgets`
- `GET /api/budgets?month=&year=`
- `GET /api/budgets/usage?month=&year=`
- `DELETE /api/budgets/{budgetId}`

Recurring transactions:

- `GET /api/recurring-transactions`
- `POST /api/recurring-transactions`
- `PUT /api/recurring-transactions/{recurringId}`
- `DELETE /api/recurring-transactions/{recurringId}`

Analytics:

- `GET /api/analytics/spend-by-category?month=&year=`
- `GET /api/analytics/monthly-trend?months=6`

Protected endpoints require:

```text
Authorization: Bearer <token>
```

## Git Branching Strategy

This repository follows GitHub Flow with feature branches merged into `develop` using `--no-ff` merge commits. `main` receives a release merge from `develop` after the feature set is stable.

Branches used:

- `main`
- `develop`
- `feature/auth`
- `feature/categories`
- `feature/transactions`
- `feature/budgets`
- `feature/recurring-jobs`
- `feature/analytics`
- `feature/docker`
- `feature/github-actions`

Commit messages follow Conventional Commits, including `feat:`, `fix:`, `chore:`, and `docs:`.

## CI

GitHub Actions runs on pushes and pull requests to `main` and `develop`:

- Backend: Java 17, `./mvnw test`, `./mvnw package`
- Frontend: Node 22, `npm ci`, `npm run build`

There is intentionally no deployment job.

## License

MIT License. See [LICENSE](LICENSE).
