# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

Backend of Akalanka Hotel POS. The workspace root's `CLAUDE.md` (two folders up) describes the whole project. Requirements are in `../../Docs/spec.md` and the target structure is in `../../Docs/architecture.md` (§3–§5).

## Team rules (same in frontend and backend)

- **Branching:** start every new feature on a new branch cut from an up-to-date `development`, named `feat/<feature_name>` (snake_case, e.g. `feat/customer_management`). Never commit feature work directly to `development` or `main`.
- **Commit history:** keep it clean and readable in both repos. Make small, focused commits, each one a single logical change, using Conventional Commits messages: `feat: add customer search by phone`, `fix: …`, `refactor: …`, `docs: …`, `chore: …`, `test: …`. Don't mix unrelated changes in one commit, and don't leave "wip" or "update" messages.
- **Currency:** show every money value in Sri Lankan Rupees as `Rs.` (e.g. `Rs. 1,250.00`): UI, bills, reports, labels, placeholders, validation and error messages, sample data and API docs. Never use `$`, `LKR` or other symbols.
- **UI/UX:** frontend pages must use modern UI/UX practices. Clean, consistent layouts with clear visual hierarchy and spacing. Loading skeletons, empty states and error states on every data view. Toasts for feedback, and confirmation dialogs for destructive actions. Inline form validation messages. Keyboard and touch friendly (large touch targets on the POS screen). Responsive and accessible (labels, focus states, contrast).

## Commands

Use `mvnw.cmd` on Windows cmd/PowerShell, and `./mvnw` in Git Bash.

```bash
./mvnw spring-boot:run                                   # run → http://localhost:8080
./mvnw clean package                                     # build WAR → target/akalanka-hotel-pos-backend-0.0.1-SNAPSHOT.war
./mvnw test                                              # all tests
./mvnw test -Dtest=OrderCalculatorTest                   # one test class
./mvnw test -Dtest=OrderCalculatorTest#appliesDiscount   # one test method
```

## Current state

- A fresh Spring Initializr project: Spring Boot **4.2.1**, Java 17, Maven, **WAR** packaging (`ServletInitializer`, Tomcat `provided`). The web starter is `spring-boot-starter-webmvc` (Boot 4 naming).
- `application.properties` has no datasource yet. With JPA and the MySQL driver on the classpath, the app **and** the `contextLoads` test fail until `spring.datasource.*` is configured (MySQL 8, schema `akalanka_hotel_pos`; see architecture §5.3).
- Dependencies still to add: spring-boot-starter-security, spring-boot-starter-validation, jjwt (api/impl/jackson), Lombok, MapStruct. The annotation processor order must be lombok → lombok-mapstruct-binding → mapstruct-processor, with `-Amapstruct.defaultComponentModel=spring`.

## Architecture (planned, see architecture.md §3)

Base package `lk.acpt.akalanka_hotel_pos_backend`. Layers: `controller` → `service` (interface) → `service/impl` → `repository` → `entity`. Other packages: `dto/request`, `dto/response`, `dto/common`, `mapper` (MapStruct), `exception`, `config`, `security`, `util`.

Rules that require reading several files to see:
- Controllers take and return DTOs only. Entities never leave the service layer, and mapping goes through MapStruct mappers.
- Services throw custom exceptions from `exception/`. `GlobalExceptionHandler` turns them into a single `ErrorResponse` JSON with an `error` code (e.g. `INSUFFICIENT_STOCK` 409, `DISCOUNT_LIMIT_EXCEEDED` 403). Error codes and statuses are listed in architecture §3.5.
- **Security:** stateless JWT (`JwtAuthFilter` before `UsernamePasswordAuthenticationFilter`), BCrypt, `@EnableMethodSecurity`. URL-level ADMIN rules are in `SecurityConfig`, method-level rules use `@PreAuthorize`, and data-dependent rules (cashier discount limit, cashiers seeing only today's orders) live in services via `SecurityUtils`. CORS is set only in `SecurityConfig`, never with `@CrossOrigin`.
- **Order placement** (`OrderServiceImpl`) runs in one `@Transactional` method: calculate totals with `OrderCalculator` (spec §5.1), check the discount limit, lock ingredients with `IngredientRepository.findAllByIdForUpdate` (PESSIMISTIC_WRITE), check and deduct stock with `StockMovement` rows, get the next bill no. `AKH-YYYYMMDD-NNNN` from the locked `bill_sequence` row, then save. Any failure rolls everything back.
- Order lines snapshot item name, code and price. Orders snapshot the service charge % and tax % in force (0 when that setting is disabled).
- **JPA:** money is `BigDecimal` (precision 12, scale 2) and stock quantities are scale 3. Enums use `EnumType.STRING`. All relations are LAZY, with `open-in-view=false`. Use `@Getter/@Setter/@Builder` on entities, not `@Data`. `BaseEntity` provides auditing timestamps (`@EnableJpaAuditing`).
- `DataSeeder` creates `admin`/`admin123` (must change password) and the single `settings` row (service charge and VAT off).
- Reports count only `COMPLETED` orders and use `Asia/Colombo` date boundaries (weeks run Monday–Sunday).
