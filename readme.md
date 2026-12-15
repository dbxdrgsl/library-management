# Enterprise Architectures — Lab 3

**Scope:** Compulsory (1p) and Homework (2p). Advanced rule engine is intentionally excluded.

## Build and run

Requirements: JDK 21+ and Maven.

```bash
mvn clean test
mvn spring-boot:run
```

The HTTP server runs at **http://localhost:8081**.

## Injection demonstration

At startup, `InjectionDemo` demonstrates constructor, field, setter and method injection.
Its console trace verifies the field is already injected when the setter executes.
Constructor injection is used for all library services and repositories.

## Configuration

In `src/main/resources/application.yaml`:

```yaml
library:
  policy: fixed
  fixed-limit: 2
  role-limits:
    student: 2
    regular: 3
    premium: 5
  event-threshold: 1
```

Switch implementations without code changes:

```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--library.policy=role
```

- **fixed** (default): every member may borrow two books.
- **role**: student 2, regular 3, premium 5.
- An event is published whenever a member's active borrowing count exceeds `event-threshold`.

## REST demonstration

```bash
curl http://localhost:8081/api/members
curl http://localhost:8081/api/books
curl http://localhost:8081/api/policy
curl -X POST 'http://localhost:8081/api/borrow?memberId=1&bookId=1'
curl -X POST 'http://localhost:8081/api/borrow?memberId=1&bookId=2'
curl http://localhost:8081/api/borrowings/active/member/1
curl -X POST http://localhost:8081/api/return/1
```

Use different book IDs for the second borrowing. A failed request receives HTTP 409 with an error message.

## Mapping to requirements

| Requirement | Implementation |
| --- | --- |
| Injection points & observable order | `di/InjectionDemo.java` |
| In-memory books/members/borrowings | `repository/*Repository.java` |
| Pluggable fixed and role policies | `policy/*` with `@ConditionalOnProperty` |
| Constructor injection | `service/BorrowingService.java`, controller and aspects |
| Validation before borrow | `aspect/BorrowingValidationAspect.java` |
| Timed borrow and return logging | `aspect/BorrowingAuditAspect.java` |
| Logging failures | `aspect/BorrowingExceptionAspect.java` |
| Custom exception | `exception/BorrowingException.java` |
| Publish/handle events | `event/*` |
| Seed data | `config/SampleData.java` |
| Tests | `src/test/java/com/example/demo` |

All data is intentionally in-memory and resets at restart; no JPA, Lombok or external database is needed.
