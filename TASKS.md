# Prime Phone Shop – Task List

Tick a box when a task is done: change `- [ ]` to `- [x]`.

Stack: Java 21 · **Spring Boot 4.2.0** · Maven · PostgreSQL 16 (Docker, port `5433`) · Flyway · JPA · Lombok

Build **one API at a time**, in this order:
migration → entity → repository → DTO → mapper → service → controller → test

---

# Part 1 – Backend

## 1. Setup

- [x] Spring Boot 4.2 project (Java 21, Maven) + `docker-compose.yml` (postgres only)
- [x] Dependencies: webmvc, data-jpa, security, validation, postgresql, flyway, lombok, actuator
- [x] `application.yml` + app connects to PostgreSQL
- [ ] Split config into `application-dev.yml` / `application-prod.yml` (env vars)
- [x] Shared: `PageResponse<T>` (+ page size default 20, max 100)
- [x] Shared: `GlobalExceptionHandler`, `ResourceNotFoundException` (+ `ErrorResponseDto`; `ProductService` now throws `ResourceNotFoundException`) + `GlobalExceptionHandlerTest` (404, 400 + `fieldErrors`, malformed JSON, missing/wrong param, 405, 500 without leaking details)
- [ ] Config: `CorsConfig`, `OpenApiConfig` (add springdoc)
- [ ] `backend/Dockerfile`

## 2. Product API – `/api/v1/products`

- [x] Migrations: brands, categories, products, product_variants, product_images, drop unique on `active` (V1–V6)
- [x] Entities: `Brand`, `Category`, `Product`, `ProductVariant`, `ProductImage`
- [x] Repositories: Brand, Category, Product, ProductVariant, ProductImage
- [x] DTOs (flat `dto/` records): `ProductSummaryDto`, `ProductDetailDto`, `ProductVariantDto`, `ProductImageDto`
- [x] `ProductMapper` (hand-written `@Component`)
- [x] `ProductService` – list active products, get product detail
- [x] `ProductController` – `GET /products` (list), `GET /products/{id}` (detail)
- [x] Demo data via `DevSeeder` + `CatalogRepositoryTest`
- [x] Move to `/api/v1/products`, add pagination (`PageResponse`) + search, return `ResponseEntity`
- [x] Controller test: `ProductControllerTest` (200, paging, search, size cap, 404)
- [x] Service test: `ProductServiceTest` (list all / search with trim, page metadata, empty result, detail, 404)
- [x] `CatalogRepositoryTest` uses test-only names/slugs/SKUs so it no longer clashes with `DevSeeder` data

## 3. Brand API – `/api/v1/brands`

- [x] Migration, entity, repository (done in Product API)
- [x] DTO: `BrandDto`
- [ ] Mapper → `BrandService` → `BrandController` (list)
- [ ] Tests

## 4. Category API – `/api/v1/categories`

- [x] Migration, entity, repository (done in Product API)
- [x] DTO: `CategoryDto`
- [ ] Mapper → `CategoryService` → `CategoryController` (list)
- [ ] Tests

## 5. Auth API – `/api/v1/auth`

- [ ] Migration `V7`: users
- [ ] Entities: `User`, `Role` (enum) → `UserRepository`
- [ ] DTOs: register / login request, auth response
- [ ] Security: add jjwt, `JwtService`, `JwtAuthFilter`, `CustomUserDetailsService`, `SecurityConfig`
- [ ] `AuthService` → `AuthController` (register / login)
- [ ] Tests (success, 400, 401)

## 6. Cart API – `/api/v1/cart`

- [ ] Migration: carts, cart_items
- [ ] Entities: `Cart`, `CartItem` → `CartRepository`
- [ ] DTOs → mapper → `CartService` → `CartController`
- [ ] Tests (own cart only, quantity ≥ 1)

## 7. Order & Checkout API – `/api/v1/orders`

- [ ] Migration: addresses, orders, order_items
- [ ] Entities: `Address`, `Order`, `OrderItem`, `OrderStatus` (enum) → `OrderRepository`
- [ ] DTOs: `CheckoutRequest`, `OrderResponse` → mapper
- [ ] `OrderService` – checkout (check stock, `OutOfStockException`), my orders, order detail
- [ ] `OrderController`
- [ ] Tests (409 out of stock, other user's order → 403/404)

## 8. Admin API – `/api/v1/admin`

- [ ] `AdminProductController` + `FileStorageService` (image upload)
- [ ] `AdminOrderController` (change order status)
- [ ] `AdminUserController`
- [ ] Tests (customer → 403)

## 9. Review API – `/api/v1/products/{productId}/reviews`

- [ ] Migration: reviews
- [ ] Entity `Review` → `ReviewRepository`
- [ ] DTOs → mapper → `ReviewService` → `ReviewController`
- [ ] Tests (rating 1–5)

## 10. Filters & Payment

- [ ] `ProductSpecification` – filter by brand, price, RAM, storage
- [ ] `PaymentService` (Stripe or VNPay) + connect to checkout / order status
- [ ] Tests

---

# Part 2 – Frontend

## 11. Setup

- [ ] React + TypeScript + Vite in `frontend/`
- [ ] Libs: react-router-dom, axios, @tanstack/react-query, react-hook-form + zod, UI lib, state lib
- [ ] `.env` (API base URL), `frontend/Dockerfile`, add to `docker-compose.yml`
- [ ] Base: `axiosClient.ts`, `formatPrice.ts`, `AppRoutes.tsx`, layout + common components

## 12. Product Pages

- [ ] `product.ts` type → `productApi.ts` → `ProductCard`, `ProductGrid`
- [ ] `HomePage`, `ProductListPage`, `ProductDetailPage` + `VariantSelector`

## 13. Auth Pages

- [ ] `user.ts` → `authApi.ts` → JWT interceptor → auth store + `useAuth`
- [ ] `LoginPage`, `RegisterPage`, `ProtectedRoute`

## 14. Cart & Checkout Pages

- [ ] `cart.ts` → `cartApi.ts` → cart store + `useCart` → `CartItem`, `CartSummary`
- [ ] `CartPage`, `CheckoutPage` (react-hook-form + zod)

## 15. Order & Admin Pages

- [ ] `order.ts` → `orderApi.ts` → `OrderTable`, `StatusBadge`
- [ ] `OrderHistoryPage`, `ProfilePage`
- [ ] `AdminRoute` + admin pages: Dashboard, Products, Orders, Users

## 16. Reviews, Search & Payment (UI)

- [ ] Reviews on `ProductDetailPage`
- [ ] `FilterSidebar` + search box with `useDebounce`
- [ ] Payment step on `CheckoutPage`

---

# Part 3 – Finish

- [ ] Run everything with `docker compose up` and test the full flow
- [ ] Write `README.md` (how to run the project)
