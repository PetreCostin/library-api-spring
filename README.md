# Library Management API

![CI](https://github.com/PetreCostin/library-api-spring/actions/workflows/ci.yml/badge.svg)

A REST API for running a library: books, members and loans, with real lending rules. Built with **Spring Boot 3**, **Spring Data JPA** and **Java 21**.

## Features

- CRUD for books, with search by title or author and pagination
- Member registration with unique emails (case-insensitive)
- Lending rules:
  - each loan lasts 14 days
  - a member can have at most 3 active loans
  - members with overdue books can't borrow
  - a member can't borrow the same book twice at once
  - late returns cost 0.50 per day
- **Optimistic locking** (`@Version`) on books, so two people can't both check out the last copy
- Errors are returned as **RFC 7807 Problem Details**, with per-field messages for validation errors
- OpenAPI/Swagger UI, Actuator health endpoint, Docker and Docker Compose (PostgreSQL)

## Tech stack

Java 21 · Spring Boot 3.4 · Spring Data JPA / Hibernate · Bean Validation · H2 (dev) / PostgreSQL (prod) · springdoc-openapi · JUnit 5 · MockMvc · AssertJ

## Getting started

```bash
./mvnw spring-boot:run      # or: mvn spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:library`)

With PostgreSQL:

```bash
docker compose up --build
```

## API

| Method | Path | Description |
| --- | --- | --- |
| GET | `/api/books?q=&page=&size=` | Search and paginate books |
| POST | `/api/books` | Add a book |
| GET / PUT / DELETE | `/api/books/{id}` | Read, update, delete |
| GET | `/api/members` | List members |
| POST | `/api/members` | Register a member |
| GET | `/api/members/{id}/loans?activeOnly=true` | A member's loans |
| POST | `/api/loans` | Borrow (`{"bookId":1,"memberId":1}`) |
| POST | `/api/loans/{id}/return` | Return a book (late fee is calculated) |
| GET | `/api/loans/overdue` | All overdue loans |

Example error:

```json
{
  "type": "about:blank",
  "title": "Business rule violated",
  "status": 422,
  "detail": "Member already has the maximum of 3 active loans",
  "instance": "/api/loans"
}
```

## Architecture

Code is organized **by feature** (`book`, `member`, `loan`), not by layer. Each feature has its own entity, repository, service, controller and DTOs.

```
src/main/java/com/petrecostin/library/
  book/      Book entity (domain rules: checkOut, checkIn, update), service, controller
  member/    Member registration
  loan/      Lending rules, overdue detection, late fees
  common/    Exceptions, ProblemDetail handler, PageResponse
  config/    Clock bean, typed LibraryProperties
```

Design notes:

- **Rich domain model.** Rules like "no copies left" live in `Book.checkOut()`, not in controllers.
- **Injected `Clock`.** The tests move time forward to check overdue loans and late fees.
- **`open-in-view: false`.** Lazy associations are read inside service transactions, and `@EntityGraph` prevents N+1 queries.
- **Typed configuration.** Lending limits are set in `application.yml` and validated at startup.

## Testing

```bash
mvn verify
```

19 tests: domain unit tests and full HTTP integration tests with MockMvc.

## License

MIT
