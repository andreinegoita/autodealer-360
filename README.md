# AutoDealer 360 — Automotive Showroom, Sales & Test Drive REST API

> Academic Spring Boot Web Programming Project — clean layered architecture, 6 JPA entities with 7 relationships (`1:1`, `1:N`, `N:M`), custom Bean Validation annotations, Spring AOP audit logging, JPQL & Native SQL queries, atomic `@Transactional` workflows, OpenAPI 3 / Swagger UI, 58 automated tests, and Postman collection.

---

## Key Features (5 MVP Modules)

1. **Car Inventory & Optional Features (`CarInventoryService`)** — CRUD for showroom vehicles, Many-to-Many optional feature catalog, multi-filter JPQL search (`brand`, `fuelType`, `status`, `minPrice`, `maxPrice`, `keyword`), and Native SQL status statistics.
2. **Customer Management (`CustomerService`)** — Customer registration with unique email & driver license validation (`@ValidDriverLicense`), keyword search, and contract-integrity protection on delete.
3. **Sales Advisor Management (`SalesAdvisorService`)** — Advisor directory filtered by department/status and transactional deactivation via JPQL `@Modifying`.
4. **Test Drive Scheduling (`TestDriveService`)** — Future test-drive booking with automatic JPQL time-slot overlap detection for both vehicle and advisor, completion with customer feedback, and cancellation.
5. **Sale Contracts & Financial Analytics (`SaleContractService`)** — Atomic `@Transactional` vehicle sale using `@Primary` `PricingStrategy` bean: creates `1:1` `SaleContract`, transitions car to `SOLD`, cancels pending test drives, confirms payment, and provides Native SQL revenue & commission analytics.

## Tech Stack

- **Java 17+** (compatible with JDK 17 & JDK 21) & **Maven** (wrapper included)
- **Spring Boot 3.4.5** (Web MVC, Data JPA / Hibernate, Bean Validation, Spring AOP)
- **PostgreSQL** (primary database) & **H2** (automated tests + optional instant demo profile)
- **SpringDoc OpenAPI 3 / Swagger UI** (`/swagger-ui.html`, `/v3/api-docs`)
- **JUnit 5, Mockito, MockMvc** (59 passing tests across services, controllers, validators, and end-to-end integration)

## Quick Start

### Option A: PostgreSQL (Default Profile)
1. Create a PostgreSQL database named `autodealer_db` in pgAdmin 4.
2. Set environment variables (never hardcode passwords):
   ```powershell
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="your_password"
   ```
3. Start the application:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   *(Optional: execute `database/seed_data.sql` in pgAdmin for sample records.)*

### Option B: Instant Demo Mode (H2 In-Memory + Auto-Seeded Data)
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```

### Web Dashboard (GUI), Swagger UI & Documentation
- **Web GUI Dashboard:** `http://localhost:8080/`
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI Spec:** `http://localhost:8080/v3/api-docs` (exported snapshot in `docs/openapi.json`)
- **Full Project Specification & Use Cases:** `docs/PROJECT_DOCUMENTATION.md` & `docs/PROJECT_DOCUMENTATION.html` (printable to PDF)
- **Postman Collection:** `postman/AutoDealer_360.postman_collection.json`
- **IntelliJ HTTP Client:** `requests.http`

## Running Automated Tests

```powershell
.\mvnw.cmd clean test
```
