# Personal Wealth Portfolio & Goal Planner

Production-style full stack wealth management application built as a modular monorepo for portfolio tracking, goal planning, analytics, recommendations, and auditability.

The project is designed to be practical to run locally while using an architecture that can be explained as a microservice-inspired system in an interview.

## Architecture

Backend:

- Java 21, Spring Boot, Maven, REST APIs
- Spring Security with stateless JWT authentication
- BCrypt password hashing
- Hibernate/JPA with PostgreSQL for transactional data
- Spring Data MongoDB for activity logs and semi-structured operational records
- Flyway migrations for database versioning
- OpenAPI/Swagger documentation
- Package boundaries by domain: `auth`, `user`, `portfolio`, `goal`, `analytics`, `recommendation`, `marketdata`, `audit`

Frontend:

- React, Vite, TypeScript
- Protected routes, auth context, reusable UI components
- Responsive dashboard shell with professional wealth product styling
- Recharts dependency included for Phase 3 analytics visualizations

Infrastructure:

- Dockerfiles for backend and frontend
- Docker Compose for frontend, backend, PostgreSQL, and MongoDB
- Environment-variable based configuration
- Cloud-ready structure for future deployment to AWS, Azure, or GCP

## Monorepo Structure

```text
personal-wealth-portfolio/
  backend/
    src/main/java/com/wealth/portfolio/
      auth/
      user/
      portfolio/
      goal/
      analytics/
      recommendation/
      marketdata/
      audit/
      common/
    src/main/resources/db/migration/
  frontend/
    src/api/
    src/auth/
    src/components/
    src/pages/
    src/routes/
    src/styles/
  docker-compose.yml
  .env.example
```

## Database Design

PostgreSQL owns core relational data:

- `users`: identity, account profile, BCrypt password hash, role
- `portfolios`: user-owned investment portfolios with base currency and risk profile
- `asset_holdings`: stocks, ETFs, crypto, bonds, cash, and mutual-fund-like assets
- `transactions`: buy, sell, deposit, and withdrawal event history
- Planned next: `goals`, `risk_assessments`

MongoDB owns append-heavy and semi-structured data:

- `activity_logs`: user activity and product events
- Planned next: `recommendation_events`, `simulation_runs`, `market_news_cache`, `audit_events`

## Implemented API Surface

Implemented endpoints:

```text
POST /api/v1/auth/register
POST /api/v1/auth/login
GET  /api/v1/auth/me
GET  /api/v1/users/profile
PUT  /api/v1/users/profile
POST /api/v1/portfolios
GET  /api/v1/portfolios
GET  /api/v1/portfolios/{id}
PUT  /api/v1/portfolios/{id}
DELETE /api/v1/portfolios/{id}
POST /api/v1/portfolios/{portfolioId}/holdings
GET  /api/v1/portfolios/{portfolioId}/holdings
PUT  /api/v1/holdings/{holdingId}
DELETE /api/v1/holdings/{holdingId}
POST /api/v1/portfolios/{portfolioId}/transactions
GET  /api/v1/portfolios/{portfolioId}/transactions
GET  /api/v1/analytics/portfolio-summary/{portfolioId}
GET  /api/v1/analytics/allocation/{portfolioId}
GET  /api/v1/analytics/performance/{portfolioId}
GET  /api/v1/analytics/live-dashboard/{portfolioId}
GET  /actuator/health
GET  /swagger-ui.html
```

Planned endpoints:

```text
/api/v1/goals
/api/v1/goals/{id}/simulate
/api/v1/recommendations/**
/api/v1/activity
/api/v1/audit
```

## Run Locally

From the project directory:

```bash
cp .env.example .env
docker compose up --build
```

Then open:

- Frontend: `http://localhost:8081`
- Backend health: `http://localhost:8080/actuator/health`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

Demo users seeded by Flyway:

```text
USER  demo.user@example.com / ChangeMe123!
ADMIN admin@example.com     / AdminChange123!
```

For local frontend development without Docker:

```bash
cd frontend
npm install
npm run dev
```

The frontend toolchain uses Vite 8, so local non-Docker frontend commands require Node `20.19+` or `22.12+`. The Docker path uses the `node:22-alpine` build image.

For local backend development without Docker, run PostgreSQL and MongoDB first, then:

```bash
cd backend
mvn spring-boot:run
```

## Phase Status

Phase 1 complete:

- Repository and monorepo structure
- Spring Boot backend bootstrap
- JWT auth foundation
- User profile endpoints
- PostgreSQL and MongoDB configuration
- Flyway user schema and demo seed users
- React/Vite frontend bootstrap
- Login, registration, protected route shell, dashboard, profile page
- Docker Compose for local full stack execution

Phase 2/3 slice complete:

- Portfolio, holdings, and transactions relational domain model
- Flyway migration with realistic seeded demo portfolio data
- Authenticated portfolio CRUD APIs
- Holding and transaction APIs
- Analytics APIs for summary, allocation, synthetic performance, and live dashboard data
- React dashboard wired to real backend data
- Live polling market ticker with animated KPI cards and Recharts visualizations
- Portfolio operations page for creating portfolios, adding holdings, and recording transactions

Remaining phases:

- Phase 3 extension: goals, simulation engine, and goal progress visualizations
- Phase 4: recommendation engine, risk questionnaire, activity and audit screens
- Phase 5: backend/frontend/E2E tests, GitHub Actions CI, production README polish

## CV Positioning

Suggested CV bullet:

```text
Built a full-stack wealth management platform using Java, Spring Boot, React, TypeScript, PostgreSQL, MongoDB, JWT security, Docker, and Recharts, featuring portfolio CRUD, holdings and transaction management, authenticated analytics APIs, live market-style dashboard polling, allocation/risk insights, and responsive financial UI.
```

## Cloud Deployment Notes

AWS:

- Backend: ECS Fargate or Elastic Beanstalk
- Frontend: S3 + CloudFront or ECS nginx container
- PostgreSQL: RDS PostgreSQL
- MongoDB: DocumentDB or MongoDB Atlas
- Secrets: AWS Secrets Manager or SSM Parameter Store
- CI/CD: GitHub Actions to ECR and ECS deploy

Azure:

- Backend: Azure Container Apps or App Service
- Frontend: Static Web Apps or Container Apps
- PostgreSQL: Azure Database for PostgreSQL
- MongoDB: Cosmos DB Mongo API or MongoDB Atlas
- Secrets: Azure Key Vault

GCP:

- Backend: Cloud Run
- Frontend: Cloud Storage + Cloud CDN or Cloud Run
- PostgreSQL: Cloud SQL for PostgreSQL
- MongoDB: MongoDB Atlas
- Secrets: Secret Manager

## Screenshots

Screenshots will be added after Phase 3 when portfolio, goal, and analytics charts are fully wired.
