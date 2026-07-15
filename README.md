# Library Management API

A REST API for managing books, members and loans in a library,
built with Spring Boot 3. Focuses on real business rules: stock
tracking, loan limits and overdue detection.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![License](https://img.shields.io/badge/License-MIT-blue)

## Features

- Book catalog with **copy/stock tracking** and unique ISBN check
- Member registration with unique email check
- **Borrow / return flow** with business rules:
  - a book can only be borrowed while copies are available
  - a member can hold at most **3 active loans** (configurable)
  - loan period is **14 days** (configurable)
  - returning a loan restores stock; double return is rejected
- **Overdue loans** endpoint
- Business rule violations return `422 Unprocessable Entity`
- Interactive API docs via Swagger UI

## Tech Stack

| Layer      | Technology                       |
|------------|----------------------------------|
| Language   | Java 17                          |
| Framework  | Spring Boot 3.3 (Web, Data JPA)  |
| Database   | H2 (in-memory, zero setup)       |
| Docs       | springdoc-openapi / Swagger UI   |
| Build      | Maven                            |
| Testing    | JUnit 5, Mockito, AssertJ        |

## Getting Started

### Prerequisites

- JDK 17+
- Maven 3.9+

### Run

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 console: `http://localhost:8080/h2-console`
  (JDBC URL: `jdbc:h2:mem:library`, user: `sa`)

Loan rules can be tuned in `application.yml`:

```yaml
library:
  max-active-loans: 3
  loan-period-days: 14
```

### Run Tests

```bash
mvn test
```

## API Reference

### Books

| Method | Endpoint             | Description        |
|--------|----------------------|--------------------|
| GET    | `/api/v1/books`      | List all books     |
| GET    | `/api/v1/books/{id}` | Get one book       |
| POST   | `/api/v1/books`      | Add a book         |
| DELETE | `/api/v1/books/{id}` | Remove a book      |

### Members

| Method | Endpoint                     | Description         |
|--------|------------------------------|---------------------|
| GET    | `/api/v1/members`            | List all members    |
| GET    | `/api/v1/members/{id}`       | Get one member      |
| GET    | `/api/v1/members/{id}/loans` | Loans of a member   |
| POST   | `/api/v1/members`            | Register a member   |
| DELETE | `/api/v1/members/{id}`       | Remove a member     |

### Loans

| Method | Endpoint                    | Description          |
|--------|-----------------------------|----------------------|
| POST   | `/api/v1/loans`             | Borrow a book        |
| POST   | `/api/v1/loans/{id}/return` | Return a loan        |
| GET    | `/api/v1/loans/overdue`     | List overdue loans   |

### Example: borrow a book

```bash
curl -X POST http://localhost:8080/api/v1/loans \
  -H "Content-Type: application/json" \
  -d '{ "bookId": 1, "memberId": 1 }'
```

Response (`201 Created`):

```json
{
  "id": 1,
  "bookId": 1,
  "bookTitle": "Clean Code",
  "memberId": 1,
  "memberName": "Jane Doe",
  "loanDate": "2026-07-15",
  "dueDate": "2026-07-29",
  "returnDate": null,
  "overdue": false
}
```

### Error Responses

| Status | Case                                        |
|--------|---------------------------------------------|
| 400    | Validation errors                           |
| 404    | Book / member / loan not found              |
| 409    | Duplicate ISBN or email                     |
| 422    | Business rule violation (stock, loan limit) |

## Project Structure

```
src/main/java/.../library
├── controller    # REST endpoints (books, members, loans)
├── service       # business logic and loan rules
├── repository    # Spring Data JPA
├── model         # JPA entities (Book, Member, Loan)
├── dto           # request/response records
└── exception     # custom exceptions + handler
```

## License

[MIT](LICENSE)
