# Prime Phone Shop – AI Development Rules

> Place this file at the repository root (`prime-phone-shop/CLAUDE.md`). AI assistants must read it before every task.
> Copy it to `AGENTS.md` too if you also use other AI coding tools.
> The project structure document is the source of truth. If a rule here conflicts with it, stop and ask.

---

## 0. Project Snapshot

| Area | Technology | Status |
|---|---|---|
| Repo layout | Monorepo: `backend/`, `frontend/`, `docker-compose.yml`, `README.md` | `backend/` and `docker-compose.yml` exist; `frontend/` and `README.md` not created yet |
| Backend | Java 21, **Spring Boot 4.2**, Maven (`backend/mvnw`), base package **`com.phoneshop.backend`** | In use |
| Database | **PostgreSQL 16** (Docker container `prime-phone-shop-db`, DB `prime-phone-shop`, host port `5433`) | In use |
| Persistence | Spring Data JPA + **Flyway** migrations | In use |
| Security | Spring Security + JWT (`jjwt`), BCrypt | `spring-boot-starter-security` added; `jjwt` not added yet |
| Mapping / boilerplate | MapStruct, Lombok | Lombok in use; MapStruct **not added yet** (`ProductMapper` is hand-written) |
| API docs | springdoc-openapi (Swagger) | Not added yet |
| Monitoring | Spring Boot Actuator (`health` endpoint exposed) | In use |
| Frontend | React + TypeScript + Vite | Not started |
| Frontend libs | react-router-dom, axios, @tanstack/react-query, react-hook-form + zod | Not started |

Dependencies marked "not added yet" are already approved by this document. Add each one when the phase that needs it starts.

---

## 1. General Rules

- Follow professional software development practices and the approved requirements and architecture in the project document.
- Work on **one task at a time** and implement only what the current task asks for.
- Do not skip development phases. Follow the build order in Section 2.
- Do not assume requirements that are not documented. If something is unclear, **ask before coding**. See Section 12, "Open Decisions".
- Do not add new dependencies, frameworks or folders outside the documented structure without approval.
- Do not rename or move existing files or packages without approval.

---

## 2. Development Phases (Build Order)

Complete phases in order. Do not start a phase until the previous one is approved.

| Phase | Scope | Main files |
|---|---|---|
| **1. Database foundation** | Flyway migrations, JPA entities, repositories. **Catalog tables done (V1–V6).** Tables for users, addresses, carts, orders and reviews are added by the phase that needs them | `db/migration/*`, `entity/*`, `repository/*` |
| **2. Catalog** | Product, Brand and Category APIs (public list/search/detail), then ProductList and ProductDetail pages | `ProductController`, `BrandController`, `CategoryController`, `ProductService`, `ProductMapper`, `ProductListPage`, `ProductDetailPage` |
| **3. Auth, Cart, Checkout** | JWT register/login, cart, checkout | `security/*`, `SecurityConfig`, `AuthController`, `CartController`, `AuthService`, `CartService`, Login/Register/Cart/Checkout pages |
| **4. Orders + Admin** | Order history, admin product/order/user management | `OrderController`, `OrderService`, `admin/*` controllers, `FileStorageService`, `pages/admin/*` |
| **5. Reviews, Search/Filters, Payment** | Reviews, `ProductSpecification` filters, payment integration | `ReviewController`, `ProductSpecification`, `PaymentService`, `FilterSidebar` |

---

## 3. Backend Architecture

### 3.1 Package structure (must follow exactly)

Source root: `backend/src/main/java/com/phoneshop/backend/`. Tests: `backend/src/test/java/com/phoneshop/backend/`.

```
com.phoneshop.backend
├── BackendApplication.java   Spring Boot entry point
├── DevSeeder.java            Inserts demo catalog data on startup when the DB is empty
├── common/          Shared helpers (currently empty)
├── config/          SecurityConfig, CorsConfig, OpenApiConfig
├── security/        JwtService, JwtAuthFilter, CustomUserDetailsService
├── controller/      Public and customer controllers
│   └── admin/       Admin-only controllers
├── service/         Business logic (interfaces + impl/ if used)
├── repository/      Spring Data JPA repositories
├── entity/          JPA entities and enums (Role, OrderStatus)
├── dto/
│   ├── request/     *Request classes
│   └── response/    *Response classes, PageResponse<T>
├── mapper/          MapStruct mappers (*Mapper)
├── specification/   JPA Specifications for filtering
└── exception/       GlobalExceptionHandler + custom exceptions
```

The project uses **layer-based packages** as documented. Do not reorganize into feature packages.
If you use `service/impl/`, apply it consistently: interface in `service/`, implementation in `service/impl/`.

**Current state:** the packages that exist today are `common/`, `controller/`, `dto/`, `entity/`, `mapper/`, `repository/` and `Service/`. The others are created when a task needs them. See Section 13 for the places where existing code differs from this structure.

### 3.2 Layer responsibilities

| Layer | Must | Must NOT |
|---|---|---|
| **Controller** | Handle HTTP, validate with `@Valid`, call one service, return `ResponseEntity<Dto>` | Contain business logic, call repositories, return entities |
| **Service** | Business logic, transactions (`@Transactional`), ownership checks, stock checks, mapping via MapStruct | Depend on HTTP classes (`HttpServletRequest`, `ResponseEntity`) |
| **Repository** | Database access only (`JpaRepository`, `JpaSpecificationExecutor` where filtering is needed) | Contain business logic |
| **Entity** | Represent a table with relationships and constraints | Be returned from controllers or accepted as request bodies |
| **DTO** | API input (`dto/request`) and output (`dto/response`) | Contain business logic |
| **Mapper** | Entity ↔ DTO conversion with MapStruct (`componentModel = "spring"`) | Perform database calls |

### 3.3 Coding conventions

- Use constructor injection (`@RequiredArgsConstructor`). No field `@Autowired`.
- Use `BigDecimal` for all money values. Never use `double` or `float`.
- Use Java records or Lombok `@Getter`/`@Builder` for DTOs. Avoid Lombok `@Data` on entities because it breaks `equals`/`hashCode` with lazy relations.
- Store enums with `@Enumerated(EnumType.STRING)`.
- Use `FetchType.LAZY` for `@ManyToOne` and `@OneToMany`. Avoid N+1 queries with `@EntityGraph` or fetch joins where needed.
- Mark read-only service methods `@Transactional(readOnly = true)`.

---

## 4. API Development

### 4.1 Conventions

- All endpoints use the prefix **`/api/v1/`**.
- Admin endpoints live under **`/api/v1/admin/`** and only in `controller/admin/`.
- Use plural, lowercase, hyphenated resource names (`/products`, `/product-variants`).
- HTTP methods: `GET` read, `POST` create, `PUT` full update, `PATCH` partial update, `DELETE` remove.

### 4.2 Base paths (derived from the documented controllers)

| Controller | Base path | Access |
|---|---|---|
| `AuthController` | `/api/v1/auth` | Public |
| `ProductController` | `/api/v1/products` | Public (list / search / detail) |
| `CategoryController` | `/api/v1/categories` | Public read |
| `BrandController` | `/api/v1/brands` | Public read |
| `CartController` | `/api/v1/cart` | Authenticated user (own cart only) |
| `OrderController` | `/api/v1/orders` | Authenticated user (own orders only) |
| `ReviewController` | `/api/v1/products/{productId}/reviews` | Public read, authenticated write |
| `AdminProductController` | `/api/v1/admin/products` | ADMIN |
| `AdminOrderController` | `/api/v1/admin/orders` | ADMIN |
| `AdminUserController` | `/api/v1/admin/users` | ADMIN |

Individual endpoints are defined per task. Do not add endpoints the task does not require.

### 4.3 Status codes

| Situation | Status |
|---|---|
| Successful read / update | `200 OK` |
| Resource created | `201 Created` (with the created DTO) |
| Successful delete with no body | `204 No Content` |
| Validation error / malformed request | `400 Bad Request` |
| Missing or invalid JWT | `401 Unauthorized` |
| Authenticated but not allowed | `403 Forbidden` |
| `ResourceNotFoundException` | `404 Not Found` |
| Duplicate (email, SKU, slug) or `OutOfStockException` | `409 Conflict` |
| Unexpected error | `500 Internal Server Error` (no stack trace in the body) |

### 4.4 Pagination

- Every collection endpoint is paginated, using Spring `Pageable`.
- Query params: `page` (0-based), `size` (default `20`, max `100`), `sort` (e.g. `sort=createdAt,desc`).
- Always return the project's `PageResponse<T>`, never Spring's raw `Page`:

```json
{
  "content": [],
  "page": 0,
  "size": 20,
  "totalElements": 0,
  "totalPages": 0,
  "last": true
}
```

### 4.5 Validation

- Validate every request DTO with Jakarta Validation (`@NotBlank`, `@Email`, `@Positive`, `@Min`, `@Max`, `@Size`).
- Examples: review `rating` 1–5; cart `quantity` ≥ 1; variant `price` > 0; `stock` ≥ 0.
- Never trust prices, totals or stock values sent by the client. Always compute them on the server.

### 4.6 Error handling

- All exceptions are handled in `exception/GlobalExceptionHandler` (`@RestControllerAdvice`).
- Use the documented custom exceptions (`ResourceNotFoundException`, `OutOfStockException`). Add new ones only when needed, in `exception/`.
- Use one consistent error body:

```json
{
  "timestamp": "2026-12-02T10:15:30Z",
  "status": 404,
  "error": "Not Found",
  "message": "Product with id 15 not found",
  "path": "/api/v1/products/15",
  "fieldErrors": { "email": "must be a well-formed email address" }
}
```

### 4.7 API documentation

- Document endpoints with springdoc annotations (`@Tag`, `@Operation`) so they appear in Swagger UI.
- Configure JWT bearer auth in `OpenApiConfig`.

---

## 5. Database

### 5.1 General

- Use **PostgreSQL 16** with Spring Data JPA.
- The database schema is managed **only by Flyway** (`src/main/resources/db/migration/`).
- Set `spring.jpa.hibernate.ddl-auto=validate`. Never use `update` or `create`.
- Never modify production data without approval.

### 5.2 Migration rules

- Never edit a migration that has already been applied. Create a new one.
- Naming: `V{next number}__{snake_case_description}.sql` (next after the existing files is **`V7__...`**).
- One logical change per migration.
- Write PostgreSQL SQL (`BIGSERIAL`/`IDENTITY`, `TIMESTAMPTZ`, `NUMERIC`). Existing tables use `BIGINT GENERATED ALWAYS AS IDENTITY` primary keys.

Applied migrations (do not edit):

| File | Change |
|---|---|
| `V1__create_brands.sql` | `brands` table |
| `V2__create_categories.sql` | `categories` table |
| `V3__create_products.sql` | `products` table + indexes on `brand_id`, `category_id` |
| `V4__create_product_variants.sql` | `product_variants` table + index on `product_id` |
| `V5__create_product_images.sql` | `product_images` table + index on `product_id` |
| `V6__drop_unique_on_products_active.sql` | Drops the accidental UNIQUE constraint on `products.active` |

### 5.3 Tables and required constraints

Created tables (as they exist in the database):

| Table | Columns | Constraints |
|---|---|---|
| `brands` | id, name, slug, logo_url, created_at | `name` UNIQUE NOT NULL; `slug` UNIQUE NOT NULL |
| `categories` | id, name, slug, created_at | `name` UNIQUE NOT NULL; `slug` UNIQUE NOT NULL |
| `products` | id, brand_id, category_id, name, slug, description, active, created_at | FKs to `brands`, `categories`; `slug` UNIQUE NOT NULL; `active` NOT NULL DEFAULT TRUE |
| `product_variants` | id, product_id, sku, color, storage_gb, ram_gb, price, stock_quantity, created_at | FK to `products` (ON DELETE CASCADE); `sku` UNIQUE NOT NULL; `price NUMERIC(12,2) >= 0`; `stock_quantity >= 0` |
| `product_images` | id, product_id, variant_id, url, sort_order, is_primary | FK to `products` (ON DELETE CASCADE); FK to `product_variants` (ON DELETE SET NULL) |

Planned tables (not created yet):

| Table | Key columns | Constraints to enforce |
|---|---|---|
| `users` | email, password_hash, full_name, phone, role, created_at | `email` UNIQUE NOT NULL; `role` NOT NULL |
| `addresses` | user_id → users, street, city, … | FK to `users` |
| `carts` | user_id | `user_id` UNIQUE (one cart per user) |
| `cart_items` | cart_id, variant_id, quantity | `quantity > 0`; UNIQUE (`cart_id`, `variant_id`) |
| `orders` | user_id, address_id, total, status, payment_method, created_at | FKs; `total NUMERIC(12,2) >= 0` |
| `order_items` | order_id, variant_id, quantity, unit_price | `quantity > 0`; `unit_price` stores the price at purchase time |
| `reviews` | product_id, user_id, rating, comment, created_at | `rating BETWEEN 1 AND 5` |

- Add indexes on all foreign keys and on columns used for filtering (brand, category, price, RAM, storage).
- Do not add tables or columns that are not documented without approval.

### 5.4 Business data rules

- Checkout runs in a single transaction: validate stock → create order and order items → decrease stock → clear the cart. Throw `OutOfStockException` if any variant has insufficient stock.
- `order_items.unit_price` is copied from the variant at checkout. Later price changes must not affect existing orders.
- Order totals are always calculated on the server.

---

## 6. Security

- Use Spring Security with a stateless JWT filter chain (`SecurityConfig` + `JwtAuthFilter`).
- Hash passwords with `BCryptPasswordEncoder`. Never store or log plain-text passwords.
- Authorization is enforced on the **backend**. Frontend route guards (`ProtectedRoute`, `AdminRoute`) are for UX only.
- Access rules:
  - Public: `POST /api/v1/auth/**`; `GET` products, brands, categories, reviews; Swagger docs (dev profile only).
  - Authenticated: cart, orders, profile, writing reviews.
  - `ROLE_ADMIN`: everything under `/api/v1/admin/**`.
- Ownership: users can only read or change **their own** cart, orders, addresses and reviews. Check this in the service layer using the authenticated user, never a `userId` from the request.
- Never return `password_hash` or any secret in a DTO.
- Never hard-code secrets. The JWT secret, token expiration, and DB credentials come from environment variables referenced in `application-*.yml`.
- The credentials in `docker-compose.yml` (`phoneshop/phoneshop`) are for local development only. Never reuse them in `application-prod.yml`.
- Do not commit `.env` files containing real secrets. Provide `.env.example` instead.
- Restrict CORS in `CorsConfig` to the configured frontend origin. No `*` in production.
- Product image uploads (`FileStorageService`): validate file type (images only) and size, and generate server-side file names.

---

## 7. Frontend Rules

- Use React + TypeScript (strict mode) + Vite and follow the documented `src/` structure.
- All HTTP calls go through `api/axiosClient.ts` (base URL from `VITE_API_BASE_URL`, JWT interceptor, 401 handling). Components never call axios directly.
- Each resource has its own API file (`productApi.ts`, `cartApi.ts`, …).
- Types in `types/` must match the backend response DTOs, including `PageResponse<T>`.
- Use **@tanstack/react-query** for server data and the chosen store (Section 12) only for client state (auth session, cart UI state).
- Build forms with **react-hook-form + zod**. Zod rules should mirror the backend validation.
- Protect pages with `ProtectedRoute` (logged-in) and `AdminRoute` (ADMIN).
- Format money only through `utils/formatPrice.ts`.
- Reusable UI lives in `components/common/`. Pages compose components and contain no API logic beyond hooks.
- Handle loading, empty and error states on every page that fetches data.

---

## 8. Testing

### Backend

- **Unit tests** for services: JUnit 5 + Mockito, in `test/java/com/phoneshop/backend/service/`.
- **Controller tests**: `@WebMvcTest` + MockMvc, in `test/java/com/phoneshop/backend/controller/`. Cover validation, status codes and security (401/403).
- **Integration tests** for repositories, migrations and checkout: use **Testcontainers PostgreSQL**, not H2, so the Flyway SQL runs against the real database engine.
- **Current state:** the only test is `CatalogRepositoryTest` (`@SpringBootTest`). It runs against the local Docker DB, so `docker compose up -d` must be running first. Testcontainers is not added yet.
- For every feature, test both success and failure cases, for example:
  - Product not found → 404
  - Invalid request body → 400 with `fieldErrors`
  - Customer calling an admin endpoint → 403
  - Checkout with insufficient stock → 409 and no stock changed
  - User accessing another user's order → 403/404
- Run `./mvnw test` from `backend/` after implementation (`.\mvnw.cmd test` in Windows PowerShell). Fix all failures before reporting completion.

### Frontend

- At minimum, `npm run build` and `npm run lint` must pass with no errors.
- Component tests (Vitest + React Testing Library) are recommended. Ask before adding the setup if it does not exist yet.

---

## 9. Configuration & Environments

- Target: `application.yml` for shared settings, `application-dev.yml` for the local Docker DB (`localhost:5433`), `application-prod.yml` with environment variables only.
- **Current state:** only `application.yml` exists. It holds the local datasource (`jdbc:postgresql://localhost:5433/prime-phone-shop`, `phoneshop/phoneshop`), `ddl-auto: validate`, `open-in-view: false`, `default_batch_fetch_size: 20`, `show-sql: true`, and Actuator `health`. Split it into dev/prod profiles before adding any real secrets.
- Demo data is inserted by `DevSeeder` (a `CommandLineRunner` that runs only when the `products` table is empty), not by a Flyway seed migration. Seed data must contain only safe demo data: no real customer data and no real passwords.
- Do not change `docker-compose.yml` ports, database name or container name without approval.

---

## 10. Git

- Do not overwrite or revert unrelated changes.
- Do not commit or push without approval.
- Keep changes limited to the current task.
- When approved to commit, use clear messages, e.g. `feat(catalog): add product list endpoint with pagination`.
- Never commit secrets, `.env`, `target/`, `node_modules/` or uploaded image files.

---

## 11. Task Completion Report

Before reporting a task as complete, provide:

1. **Changed files** – list of created, modified and deleted files.
2. **Implementation decisions** – key choices and why.
3. **API endpoints** – method, path, access level, short description.
4. **Database changes** – new migrations, if any.
5. **Tests** – commands run, number passed or failed, and which success and failure cases are covered.
6. **Known limitations** – anything incomplete, assumed or left for a later phase.
7. **Open questions** – anything that needs a decision.

Then **stop and wait for approval** before starting the next feature or phase.

---

## 12. Open Decisions (ask before implementing, do not assume)

These are not decided in the project document. The AI must ask when a task depends on them:

| # | Decision | Needed in |
|---|---|---|
| 1 | Values of the `Role` enum (proposed: `CUSTOMER`, `ADMIN`) | Phase 1 |
| 2 | Values and allowed transitions of `OrderStatus` | Phase 1 / 4 |
| 3 | Payment provider: Stripe or VNPay | Phase 5 |
| 4 | State library: Zustand or Redux Toolkit (pick one, do not mix) | Phase 2 |
| 5 | UI library: Tailwind CSS, MUI or Ant Design | Phase 2 |
| 6 | Full columns of `addresses` (document shows `street, city, …`) | Phase 1 |
| 7 | Image storage location (local disk or cloud storage) | Phase 4 |
| 8 | JWT expiry time and whether refresh tokens are needed | Phase 3 |
| 9 | Use `service/impl/` interfaces or plain service classes | Phase 1 |
| 10 | Whether to add backend and frontend services to `docker-compose.yml` (only `db` is defined) | When requested |

---

## 13. Known Deviations (existing code vs. these rules)

The existing code does not yet follow every rule above. Do **not** fix these on your own initiative. Each fix needs approval and its own task, and renames need approval under Section 1. Until a fix is approved, match the existing code when you touch these areas.

| # | Area | Current code | Rule |
|---|---|---|---|
| 1 | Service package | `com.phoneshop.backend.Service` (capital S) | Lowercase `service` |
| 2 | DTO layout | Flat `dto/` with `*Dto` records (`ProductSummaryDto`, `ProductDetailDto`, …) | `dto/request/*Request`, `dto/response/*Response` |
| 3 | Mapper | Hand-written `@Component` `ProductMapper` | MapStruct mapper |
| 4 | API prefix | `ProductController` is mapped to `/products` | `/api/v1/products` |
| 5 | Pagination | `GET /products` returns a plain `List` | `PageResponse<T>` with `Pageable` |
| 6 | Controller return type | Returns DTOs directly | `ResponseEntity<Dto>` |
| 7 | Error handling | `ProductService` throws `ResponseStatusException`; no `exception/` package | `ResourceNotFoundException` + `GlobalExceptionHandler` |
| 8 | Timestamps | Columns use `TIMESTAMP` | `TIMESTAMPTZ` |
| 9 | Variant price | `CHECK (price >= 0)` | `price > 0` |
| 10 | Stock column | `stock_quantity` | Documented as `stock`; keep `stock_quantity` (already applied) |
| 11 | Config profiles | Only `application.yml`, with credentials inline | `application-dev.yml` / `application-prod.yml` with env vars |
| 12 | Integration tests | `@SpringBootTest` against the local Docker DB | Testcontainers PostgreSQL |
