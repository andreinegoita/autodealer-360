# AutoDealer 360 — Showroom, Vânzări Auto & Test Drive Management System

**Disciplina:** Programare Web cu Java (Spring Boot, REST API, Spring Data JPA, PostgreSQL)  
**Tehnologii:** Java 17 / 21, Spring Boot 3.4.5, Spring Web MVC, Spring Data JPA (Hibernate), Spring AOP, Jakarta Validation, PostgreSQL, H2 (Tests & Demo Profile), OpenAPI 3 / Swagger UI, JUnit 5 & Mockito.

---

## 1. Prezentarea Domeniului de Business

**AutoDealer 360** este o aplicație backend de tip REST API destinată administrării activității unui showroom auto modern (dealership). Platforma centralizează întregul flux operațional: de la gestionarea inventarului de vehicule noi și rulate împreună cu dotările lor opționale, evidența clienților și a consultanților de vânzări, până la programarea ședințelor de test-drive fără suprapuneri de orar și semnarea contractelor de vânzare cu calcul automat al prețului final, al comisioanelor și actualizarea atomică a stocului de mașini.

---

## 2. Cerințe de Business (10 Business Requirements)

| Cod | Cerință de Business |
|---|---|
| **BR-01** | Sistemul trebuie să permită înregistrarea, actualizarea, căutarea și ștergerea vehiculelor din inventarul showroom-ului (`CarListing`), identificând unic fiecare vehicul prin seria de șasiu (**VIN**). |
| **BR-02** | Sistemul trebuie să gestioneze un catalog de dotări opționale auto (`CarFeature` — ex. trapă panoramică, pilot automat adaptiv, pachet sport) și asocierea de tip mulți-la-mulți (`N:M`) a acestora la vehicule, reflectând prețul dotărilor în evaluarea totală. |
| **BR-03** | Sistemul trebuie să ofere filtrare și căutare avansată în inventar după marcă, tip combustibil, status (`AVAILABLE`, `RESERVED`, `SOLD`), interval de preț (minim/maxim) și cuvânt cheie. |
| **BR-04** | Sistemul trebuie să permită înregistrarea și administrarea clienților (`Customer`) cu date de contact unice (e-mail unic) și număr de permis de conducere validat pentru eligibilitatea la test-drive. |
| **BR-05** | Sistemul trebuie să gestioneze echipa de consultanți de vânzări (`SalesAdvisor`), organizați pe departamente (`NEW_CARS`, `CERTIFIED_PRE_OWNED`, `LUXURY`, `ELECTRIC`, `FLEET`), cu rată individuală de comision și stare activ/inactiv. |
| **BR-06** | Sistemul trebuie să permită programarea ședințelor de test-drive (`TestDrive`) între un client, un vehicul disponibil și un consultant activ, prevenind automat conflictele de orar (suprapunerile pe același vehicul sau același consultant). |
| **BR-07** | Sistemul trebuie să permită finalizarea ședințelor de test-drive cu înregistrarea feedback-ului clientului, precum și anularea programărilor viitoare. |
| **BR-08** | Sistemul trebuie să gestioneze semnarea contractelor de vânzare (`SaleContract`) într-o relație strictă 1-la-1 cu vehiculul vândut, într-o **tranzacție atomică**: calculează prețul final (preț bază + dotări - discount) și comisionul consultantului, emite contractul, marchează mașina `SOLD` și anulează automat eventualele test-drive-uri programate ulterior pentru acel vehicul. |
| **BR-09** | Sistemul trebuie să ofere confirmarea plății contractelor și rapoarte agregate în timp real (număr vehicule pe status, venit total din vânzări, total comisioane) utilizând interogări optimizate la nivel de bază de date (JPQL și Native SQL). |
| **BR-10** | Sistemul trebuie să valideze riguros toate datele de intrare (inclusiv validatori custom pentru seria VIN și permisul de conducere), să trateze unitar erorile prin răspunsuri HTTP structurate, să auditeze apelurile serviciilor prin Spring AOP și să expună documentație interactivă OpenAPI / Swagger. |

---

## 3. Funcționalități Principale pentru Faza MVP (5 Main Features)

Fiecare funcționalitate MVP este implementată printr-un **Service Bean dedicat** (1 service / feature) și un **REST Controller dedicat**, respectând principiile SOLID și separarea pe straturi (`Controller → Service → Repository → Database`).

### Feature 1: Inventar Vehicule & Dotări Opționale (`CarInventoryService`)
- **Cerințe acoperite:** BR-01, BR-02, BR-03, BR-09, BR-10
- **Descriere:** Permite administrarea completă (CRUD) a mașinilor din showroom și a catalogului de dotări opționale. Include asocierea tranzacțională `N:M` dintre o mașină și dotările ei, filtrarea multi-criteriu prin JPQL (marcă, combustibil, status, interval de preț, căutare după cuvânt cheie), protejarea mașinilor deja vândute împotriva ștergerii și agregarea statisticilor de inventar pe status prin Native SQL.

### Feature 2: Gestiunea Clienților (`CustomerService`)
- **Cerințe acoperite:** BR-04, BR-10
- **Descriere:** Permite înregistrarea, căutarea (JPQL după nume, prenume sau e-mail), actualizarea și ștergerea clienților. Impune unicitatea adresei de e-mail și a numărului de permis de conducere, validează formatul permisului cu adnotarea custom `@ValidDriverLicense` și previne ștergerea unui client care are contracte de vânzare asociate.

### Feature 3: Gestiunea Consultanților de Vânzări (`SalesAdvisorService`)
- **Cerințe acoperite:** BR-05, BR-10
- **Descriere:** Administrează consultanții auto (creare, listare cu filtrare după departament și stare activă, actualizare) și permite dezactivarea controlată a unui consultant folosind o interogare JPQL `@Modifying` în context `@Transactional`, păstrând istoricul vânzărilor și al test-drive-urilor.

### Feature 4: Programări Test Drive (`TestDriveService`)
- **Cerințe acoperite:** BR-06, BR-07, BR-10
- **Descriere:** Gestionează ciclul de viață al programărilor de test-drive (`SCHEDULED` → `COMPLETED` / `CANCELLED`). La programare validează că vehiculul este `AVAILABLE`, consultantul este `active`, data este în viitor și nu există niciun conflict de interval orar pe vehicul sau consultant (verificare prin interogare JPQL). Permite înregistrarea feedback-ului la finalizare și anularea prin `@Modifying`.

### Feature 5: Contracte de Vânzare & Analiză Financiară (`SaleContractService`)
- **Cerințe acoperite:** BR-08, BR-09, BR-10
- **Descriere:** Orchestrează procesul critic de vânzare al unui vehicul. Folosește bean-ul injectat `PricingStrategy` (`@Primary`) pentru a calcula prețul final (`basePrice + featuresPrice - discountAmount`) și comisionul consultantului. Într-o singură tranzacție atomică (`@Transactional`), creează `SaleContract` (unic `1:1` cu `CarListing`), trece vehiculul în `SOLD` și anulează automat test-drive-urile rămase în stare `SCHEDULED` pentru mașina respectivă. Oferă confirmarea plății (`SIGNED` → `PAID`) și raport financiar prin Native SQL (`GET /api/contracts/analytics/revenue`).

---

## 4. Cazuri de Utilizare (Use Cases)

### UC-01: Adăugare vehicul nou și asociere dotări opționale
- **Actor:** Administrator Showroom / Manager Inventar
- **Precondiții:** Există cel puțin o dotare în catalogul de dotări (`POST /api/features`).
- **Flux principal:**
  1. Actorul trimite `POST /api/cars` cu datele vehiculului (VIN, marcă, model, an, kilometraj, combustibil, transmisie, CP, preț).
  2. Sistemul validează datele (`@Valid`, `@ValidVin`) și verifică unicitatea VIN-ului.
  3. Sistemul persistă vehiculul cu status inițial `AVAILABLE` și returnează `201 Created`.
  4. Actorul apelează `POST /api/cars/{carId}/features/{featureId}` pentru a asocia dotări opționale.
  5. Sistemul atașează dotarea în tabela de legătură `car_listing_features` și returnează vehiculul actualizat (`200 OK`).
- **Fluxuri alternative / Excepții:**
  - VIN invalid (nu are 17 caractere sau conține `I`, `O`, `Q`) → `400 Bad Request` cu detalii pe câmpul `vin`.
  - VIN deja existent în baza de date → `409 Conflict`.
  - ID vehicul sau ID dotare inexistent → `404 Not Found`.

### UC-02: Căutare avansată vehicule în inventar
- **Actor:** Client / Consultant Vânzări
- **Precondiții:** Există vehicule înregistrate în baza de date.
- **Flux principal:**
  1. Actorul apelează `GET /api/cars?brand=BMW&fuelType=HYBRID&status=AVAILABLE&minPrice=30000&maxPrice=70000`.
  2. Sistemul execută interogarea JPQL parametrizată și returnează lista de vehicule care respectă toate criteriile (`200 OK`).

### UC-03: Înregistrare client nou cu validare permis
- **Actor:** Consultant Vânzări
- **Flux principal:**
  1. Actorul trimite `POST /api/customers` cu prenume, nume, e-mail, telefon și număr permis de conducere (`ex. RO-1234567`).
  2. Sistemul validează câmpurile standard și formatul permisului prin `@ValidDriverLicense`, verifică unicitatea e-mailului și a permisului și salvează clientul (`201 Created`).
- **Fluxuri alternative:**
  - Format permis invalid sau e-mail invalid → `400 Bad Request`.
  - E-mail sau permis duplicat → `409 Conflict`.

### UC-04: Dezactivare consultant de vânzări
- **Actor:** Manager Showroom
- **Flux principal:**
  1. Actorul apelează `PATCH /api/advisors/{id}/deactivate`.
  2. Sistemul execută interogarea JPQL `@Modifying` pentru a seta `active = false` și returnează consultantul actualizat (`200 OK`).
- **Postcondiții:** Consultantul nu mai poate fi alocat la noi test-drive-uri sau contracte de vânzare, dar istoricul său rămâne intact.

### UC-05: Programare test-drive cu detecție conflict de orar
- **Actor:** Client / Consultant Vânzări
- **Precondiții:** Există un client, un vehicul cu status `AVAILABLE` și un consultant cu `active = true`.
- **Flux principal:**
  1. Actorul trimite `POST /api/test-drives` cu `customerId`, `carListingId`, `salesAdvisorId`, `scheduledAt` (dată viitoare) și `durationMinutes`.
  2. Sistemul verifică disponibilitatea vehiculului, starea activă a consultantului și absența suprapunerilor în fereastra de timp pentru vehicul și consultant.
  3. Sistemul salvează programarea cu status `SCHEDULED` și returnează `201 Created`.
- **Fluxuri alternative:**
  - Vehiculul este deja `SOLD` sau `RESERVED` → `409 Conflict`.
  - Consultantul este inactiv → `409 Conflict`.
  - Există deja un test-drive suprapus pentru mașină sau consultant → `409 Conflict`.
  - Data programării este în trecut → `400 Bad Request`.

### UC-06: Finalizare test-drive și înregistrare feedback
- **Actor:** Consultant Vânzări
- **Precondiții:** Există un test-drive în status `SCHEDULED`.
- **Flux principal:**
  1. Actorul apelează `PATCH /api/test-drives/{id}/complete` cu nota de feedback a clientului.
  2. Sistemul actualizează statusul în `COMPLETED`, salvează feedback-ul și returnează `200 OK`.

### UC-07: Semnare contract de vânzare (Tranzacție Atomică)
- **Actor:** Consultant Vânzări & Client
- **Precondiții:** Vehiculul este `AVAILABLE` (sau `RESERVED`), consultantul este activ, nu există deja un contract pentru acel vehicul.
- **Flux principal:**
  1. Actorul trimite `POST /api/contracts` cu `carListingId`, `customerId`, `salesAdvisorId`, `discountAmount` și `paymentMethod`.
  2. În cadrul unei singure tranzacții `@Transactional`:
     - Calculează `featuresPrice` (suma prețurilor dotărilor atașate vehiculului).
     - Validează că discount-ul nu depășește 25% din prețul total brut (regulă de business).
     - Calculează `finalPrice` și `advisorCommission` prin bean-ul `PricingStrategy`.
     - Generează un număr unic de contract (`AD-YYYY-XXXXXX`), salvează `SaleContract` (`1:1` cu vehiculul).
     - Actualizează statusul vehiculului la `SOLD`.
     - Anulează automat orice test-drive `SCHEDULED` rămas pe acel vehicul.
  3. Sistemul face COMMIT și returnează `201 Created` cu contractul complet.
- **Fluxuri alternative:**
  - Vehicul deja `SOLD` → `409 Conflict` (ROLLBACK automat, nicio modificare în DB).
  - Discount > 25% din prețul brut → `409 Conflict` (ROLLBACK automat).

### UC-08: Confirmare plată contract și vizualizare raport financiar
- **Actor:** Manager Showroom / Departament Financiar
- **Flux principal:**
  1. Actorul apelează `PATCH /api/contracts/{id}/pay` pentru a marca un contract `SIGNED` drept `PAID`.
  2. Actorul apelează `GET /api/contracts/analytics/revenue` pentru a obține numărul total de contracte plătite, venitul total încasat și totalul comisioanelor consultanților (calculat prin Native SQL).

---

## 5. Modelul de Date (6 Entități & 7 Relații JPA)

### Entități Persistate (PostgreSQL)
1. **`customers`** (`Customer`) — clienții dealership-ului.
2. **`sales_advisors`** (`SalesAdvisor`) — consultanții de vânzări.
3. **`car_listings`** (`CarListing`) — vehiculele din inventar.
4. **`car_features`** (`CarFeature`) — catalogul de dotări opționale.
5. **`test_drives`** (`TestDrive`) — programările de test-drive.
6. **`sale_contracts`** (`SaleContract`) — contractele de vânzare.

### Relații JPA Implementate (acoperă 1:1, 1:N / N:1 și N:M)
1. `CarListing` **(N) ↔ (M)** `CarFeature` — `@ManyToMany` (tabela de legătură `car_listing_features`)
2. `Customer` **(1) ↔ (N)** `TestDrive` — `@OneToMany` / `@ManyToOne` (`test_drives.customer_id`)
3. `CarListing` **(1) ↔ (N)** `TestDrive` — `@OneToMany` / `@ManyToOne` (`test_drives.car_listing_id`)
4. `SalesAdvisor` **(1) ↔ (N)** `TestDrive` — `@OneToMany` / `@ManyToOne` (`test_drives.sales_advisor_id`)
5. `CarListing` **(1) ↔ (1)** `SaleContract` — `@OneToOne` (`sale_contracts.car_listing_id` UNIQUE NOT NULL)
6. `Customer` **(1) ↔ (N)** `SaleContract` — `@OneToMany` / `@ManyToOne` (`sale_contracts.customer_id`)
7. `SalesAdvisor` **(1) ↔ (N)** `SaleContract` — `@OneToMany` / `@ManyToOne` (`sale_contracts.sales_advisor_id`)

### Diagramă ER (Mermaid)

```mermaid
erDiagram
    CUSTOMERS ||--o{ TEST_DRIVES : books
    CUSTOMERS ||--o{ SALE_CONTRACTS : signs
    SALES_ADVISORS ||--o{ TEST_DRIVES : supervises
    SALES_ADVISORS ||--o{ SALE_CONTRACTS : closes
    CAR_LISTINGS ||--o{ TEST_DRIVES : used_in
    CAR_LISTINGS ||--o| SALE_CONTRACTS : sold_via
    CAR_LISTINGS }o--o{ CAR_FEATURES : equipped_with

    CUSTOMERS {
        BIGINT id PK
        VARCHAR first_name
        VARCHAR last_name
        VARCHAR email UK
        VARCHAR phone
        VARCHAR driver_license_number UK
        TIMESTAMP created_at
    }
    SALES_ADVISORS {
        BIGINT id PK
        VARCHAR full_name
        VARCHAR employee_code UK
        VARCHAR email UK
        VARCHAR department
        DECIMAL commission_rate
        BOOLEAN active
    }
    CAR_LISTINGS {
        BIGINT id PK
        VARCHAR vin UK
        VARCHAR brand
        VARCHAR model
        INT manufacture_year
        INT mileage_km
        VARCHAR fuel_type
        VARCHAR transmission
        INT horse_power
        DECIMAL price
        VARCHAR status
        TIMESTAMP created_at
    }
    CAR_FEATURES {
        BIGINT id PK
        VARCHAR code UK
        VARCHAR name
        VARCHAR category
        DECIMAL extra_price
    }
    TEST_DRIVES {
        BIGINT id PK
        TIMESTAMP scheduled_at
        INT duration_minutes
        VARCHAR status
        VARCHAR feedback_notes
        BIGINT customer_id FK
        BIGINT car_listing_id FK
        BIGINT sales_advisor_id FK
    }
    SALE_CONTRACTS {
        BIGINT id PK
        VARCHAR contract_number UK
        DECIMAL base_price
        DECIMAL features_price
        DECIMAL discount_amount
        DECIMAL final_price
        DECIMAL advisor_commission
        VARCHAR payment_method
        VARCHAR status
        TIMESTAMP signed_at
        BIGINT car_listing_id FK_UK
        BIGINT customer_id FK
        BIGINT sales_advisor_id FK
    }
```

---

## 6. Maparea Conceptelor din Laboratoare (Lab 1 – Lab 9)

| Laborator | Concepte implementate în AutoDealer 360 |
|---|---|
| **Lab 1 — Spring Core (IoC & DI)** | Constructor Injection în toate serviciile și controllerele; interfața `PricingStrategy` cu două implementări (`StandardPricingStrategy` marcat `@Primary` și `FleetPricingStrategy` înregistrat ca `@Component("fleetPricingStrategy")`); configurare `@Bean` în `OpenApiConfig`. |
| **Lab 2 — Bean Scopes & Spring AOP** | `ServiceAuditAspect` (`@Aspect`, `@Around` pe `ro.autodealer.service..*`) pentru logarea duratei de execuție și auditarea apelurilor/erorilor din stratul de business. |
| **Lab 3–5 — Spring Web MVC & REST** | 5 controllere `@RestController` cu 30 endpoint-uri REST (`GET`, `POST`, `PUT`, `PATCH`, `DELETE`), DTO-uri separate pentru Request/Response, statusuri HTTP semantice (`200`, `201`, `204`, `400`, `404`, `409`). |
| **Lab 6 — Validation & Exception Handling** | Jakarta Validation pe toate DTO-urile + **2 adnotări custom** (`@ValidVin`, `@ValidDriverLicense`); `@RestControllerAdvice` (`GlobalExceptionHandler`) cu payload standard `ApiErrorResponse`. |
| **Lab 7–8 — PostgreSQL, JPA & Hibernate** | 6 entități JPA cu `@GeneratedValue(strategy = GenerationType.IDENTITY)`, `@Enumerated(EnumType.STRING)`, toate cele 3 tipuri de relații (`@OneToOne`, `@OneToMany`/`@ManyToOne`, `@ManyToMany`), 6 repository-uri `JpaRepository`. |
| **Lab 9 — Queries & Transactions** | Derived Query Methods, interogări **JPQL** (`@Query` + `@Param`), interogări **Native SQL** (`nativeQuery = true`), `@Modifying` + `@Transactional`, tranzacție atomică multi-write la vânzare + test de integrare cu verificare rollback. |
| **Documentație & Testare** | Swagger UI (`/swagger-ui.html`) + OpenAPI JSON (`/v3/api-docs`); teste unitare Mockito pe toate cele 5 servicii + `@WebMvcTest` pe toate cele 5 controllere + teste pe validatorii custom + test integrare `@SpringBootTest` pe H2; colecție Postman completă. |

---

## 7. Referință API REST & Swagger

După pornirea aplicației, documentația interactivă Swagger este disponibilă la:
- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs` (export salvat și în `docs/openapi.json`)

| Feature | Metodă | Endpoint | Descriere |
|---|---|---|---|
| **F1: Inventar & Dotări** | `POST` | `/api/cars` | Adaugă un vehicul nou în inventar |
| | `GET` | `/api/cars` | Listează/filtrează vehicule (`brand`, `fuelType`, `status`, `minPrice`, `maxPrice`, `keyword`) |
| | `GET` | `/api/cars/{id}` | Returnează detaliile unui vehicul |
| | `PUT` | `/api/cars/{id}` | Actualizează un vehicul existent |
| | `DELETE` | `/api/cars/{id}` | Șterge un vehicul nevândut |
| | `POST` | `/api/features` | Adaugă o dotare opțională în catalog |
| | `GET` | `/api/features` | Listează dotările (opțional filtrare `category`) |
| | `POST` | `/api/cars/{carId}/features/{featureId}` | Asociază o dotare opțională unui vehicul (`N:M`) |
| | `GET` | `/api/cars/stats/by-status` | Statistici inventar pe status (Native SQL) |
| **F2: Clienți** | `POST` | `/api/customers` | Înregistrează un client nou |
| | `GET` | `/api/customers` | Listează/caută clienți (`keyword`) |
| | `GET` | `/api/customers/{id}` | Returnează detaliile unui client |
| | `PUT` | `/api/customers/{id}` | Actualizează datele clientului |
| | `DELETE` | `/api/customers/{id}` | Șterge un client fără contracte |
| **F3: Consultanți** | `POST` | `/api/advisors` | Adaugă un consultant de vânzări |
| | `GET` | `/api/advisors` | Listează/filtrează consultanți (`department`, `active`) |
| | `GET` | `/api/advisors/{id}` | Returnează detaliile unui consultant |
| | `PUT` | `/api/advisors/{id}` | Actualizează datele consultantului |
| | `PATCH` | `/api/advisors/{id}/deactivate` | Dezactivează consultantul (`@Modifying`) |
| **F4: Test Drive** | `POST` | `/api/test-drives` | Programează un test-drive (cu detecție conflict orar) |
| | `GET` | `/api/test-drives` | Listează/filtrează programările (`status`, `customerId`, `carId`) |
| | `GET` | `/api/test-drives/{id}` | Returnează detaliile unei programări |
| | `PATCH` | `/api/test-drives/{id}/complete` | Finalizează programarea și salvează feedback |
| | `PATCH` | `/api/test-drives/{id}/cancel` | Anulează programarea (`@Modifying`) |
| **F5: Contracte & Analiză** | `POST` | `/api/contracts` | Semnează contract vânzare (tranzacție atomică `1:1`) |
| | `GET` | `/api/contracts` | Listează/filtrează contracte (`status`, `advisorId`) |
| | `GET` | `/api/contracts/{id}` | Returnează detaliile unui contract |
| | `GET` | `/api/contracts/car/{carId}` | Returnează contractul aferent unui vehicul |
| | `PATCH` | `/api/contracts/{id}/pay` | Confirmă plata contractului |
| | `GET` | `/api/contracts/analytics/revenue` | Raport venituri & comisioane (Native SQL) |

---

## 8. Ghid de Configurare, Rulare și Testare

### 8.1. Configurare PostgreSQL (Mod Principal)
1. În **pgAdmin 4**, creați baza de date `autodealer_db`.
2. Setați variabilele de mediu (în IntelliJ IDEA → *Run/Debug Configurations* sau în terminal):
   ```powershell
   $env:DB_USERNAME="postgres"
   $env:DB_PASSWORD="parola_ta_postgresql"
   ```
3. Porniți aplicația:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   Hibernate va genera automat toate tabelele și constrângerile în PostgreSQL (`ddl-auto=update`). Opțional, puteți rula scriptul `database/seed_data.sql` pentru date demonstrative inițiale.

### 8.2. Mod Rapid Demo cu H2 (fără instalare PostgreSQL)
Pentru o demonstrație rapidă pe orice laptop fără PostgreSQL pornit, utilizați profilul `h2`:
```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=h2"
```
Consola H2 va fi disponibilă la `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:autodealer_demo`, user `sa`, parolă goală).

### 8.3. Rulare Teste Automate
Toate testele folosesc profilul `test` (bază H2 în memorie, fără dependență de PostgreSQL):
```powershell
.\mvnw.cmd clean test
```

### 8.4. Demonstrare cu Postman
1. Deschideți **Postman** și importați fișierul `postman/AutoDealer_360.postman_collection.json`.
2. Colecția este organizată în 6 foldere (cele 5 funcționalități MVP + scenarii de validare și reguli de business) și salvează automat ID-urile create în variabilele colecției (`carId`, `featureId`, `customerId`, `advisorId`, `testDriveId`, `contractId`).
3. Rulați secvențial request-urile (sau cu **Collection Runner**) pentru a demonstra întregul flux end-to-end.
