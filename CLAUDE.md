# ShopSphere (Android) — Project Guide for Claude

## Purpose

Native Android rewrite of the existing Flutter **ShopSphere** e-commerce app, built with Kotlin and
Jetpack Compose. The primary objective is **learning Jetpack Compose** hands-on (declarative UI,
composables, state, layouts, navigation, Material 3, animations, UI testing) while applying modern
Android architecture: MVVM, Clean Architecture, Coroutines/Flow, DI, and lifecycle-aware state.

Build it progressively, feature by feature. Prefer clear, idiomatic, well-structured code over
clever shortcuts; this is a teaching codebase as much as a product.

## Reference app (Flutter)

- Location: `/Users/ashishgupta/FlutterProjects/shop-sphere` (`lib/` holds the source, `assets/` the images/fonts).
- It uses GetX, hardcoded/static data, and **no real backend** (`lib/utils/http/http_client.dart` has
  `_baseUrl = "your_base_url"`). Do not copy its data layer; only mirror its screens, flows and look.
- Font: Poppins (`assets/fonts/`). Icons: Iconsax. Bottom nav tabs: Home, Store, Wishlist, Profile.
- Screen inventory to recreate (from `lib/features/`):
  - **authentication**: onboarding (pager + indicator), login, signup, verify email, forgot password, reset password.
  - **shop**: home (header, search, categories row, promo banner carousel, popular products grid),
    store (brands showcase + category tabs), all products (sortable), brand list, brand products,
    sub-category, product details (image slider, meta data, attributes/variants, rating & share,
    bottom add-to-cart bar), product reviews (overall rating + progress bars + review cards),
    cart, checkout (billing address, amount, payment method), order list, wishlist.
  - **personalization**: profile, profile menu, settings, address list, add new address.
  - **common widgets**: app bar, product cards (vertical/horizontal), brand card, rounded/circular
    containers, curved-edge header, section heading, price/title texts, rating bar, choice chips,
    grid layout, settings tile, success screen.
- When in doubt about UI, open the corresponding Dart file and mirror it in Compose.

## Tech stack (fixed decisions — do not substitute)

| Area | Choice |
| --- | --- |
| Language | Kotlin (latest stable) |
| UI | Jetpack Compose + Material 3 |
| Architecture | Clean Architecture + MVVM, UDF |
| Async | Kotlin Coroutines + Flow |
| DI | **Koin** (overrides the README's Hilt mention) |
| Networking | Ktor Client (OkHttp engine) + Kotlinx Serialization |
| Navigation | Navigation Compose, **type-safe** (`@Serializable` routes) |
| Local DB | Room |
| Preferences | DataStore (Preferences) |
| State | ViewModel + StateFlow |
| Images | Coil (Compose) |
| Build | Gradle Kotlin DSL + Version Catalog (`gradle/libs.versions.toml`) |
| Tests | JUnit, MockK, Turbine, kotlinx-coroutines-test, Compose UI test |

Use the latest stable versions. Add every dependency through the version catalog; never inline
coordinates in `app/build.gradle.kts`.

## Backend: DummyJSON (decision made 2026-11-04)

The Flutter app has no backend, so the Android app uses the free, open-source **DummyJSON** API.

- Base URL: `https://dummyjson.com`
- Docs: https://dummyjson.com/docs · Source: https://github.com/Ovi/DummyJSON (open source, custom license; free for dev/testing use)
- Why: the only free fake-store API with everything the screens need in one place: products with
  `brand`, multiple `images`, `thumbnail`, `discountPercentage`, `rating`, `stock`, `tags`, embedded
  `reviews`, categories, full-text search, sort, pagination, JWT auth with refresh, users with
  `address`, and carts. Fake Store API (20 products, no brands/reviews) and Platzi Fake Store
  (no brands/ratings/reviews) were rejected as too thin.
- Rate limit: **100 requests/minute** (see `x-ratelimit-*` headers). Cache product data in Room
  and avoid refetching on every recomposition/navigation.
- Dataset size (verified live): 194 products, ~24 categories, 63 brands.

### Endpoint map (verified 2026-11-04)

| App feature | Endpoint | Notes |
| --- | --- | --- |
| Login | `POST /auth/login` `{username,password,expiresInMins?}` | returns `accessToken`, `refreshToken`, user fields |
| Current user | `GET /auth/me` (Bearer) | |
| Refresh token | `POST /auth/refresh` `{refreshToken,expiresInMins?}` | |
| Signup | `POST /users/add` | **simulated** (returns new id, not persisted) |
| Products (paged) | `GET /products?limit=&skip=&select=&sortBy=&order=` | response `{products,total,skip,limit}` |
| Product details | `GET /products/{id}` | includes `images[]`, `reviews[]`, `dimensions`, `warrantyInformation`, `shippingInformation`, `returnPolicy`, `availabilityStatus` |
| Search | `GET /products/search?q=` | supports limit/skip/select |
| Categories | `GET /products/categories` | `[{slug,name,url}]`; `GET /products/category-list` returns slugs only |
| Products by category | `GET /products/category/{slug}` | supports limit/skip/sort |
| Brands | derive from `GET /products?limit=0&select=brand,thumbnail` | no brands endpoint exists; group client-side (some products have no `brand`) |
| Users / addresses | `GET /users/{id}`, `GET /users?limit=&skip=` | `address{address,city,state,stateCode,postalCode,country,coordinates}` |
| Carts | `GET /carts/user/{userId}`, `POST /carts/add`, `PUT /carts/{id}`, `DELETE /carts/{id}` | writes are **simulated** |

Test credentials: any user from `GET /users` works, e.g. `username: emilys`, `password: emilyspass`.
Image CDN: `https://cdn.dummyjson.com/...` (`.webp`); load with Coil.

### Consequences for the data layer

- **POST/PUT/DELETE on DummyJSON do not persist.** Treat the API as read-only catalog + auth.
  Cart, wishlist, orders, saved addresses, and settings are the app's own state and live in
  **Room** (cart/wishlist/orders/addresses) and **DataStore** (auth tokens, onboarding-done flag,
  theme). Checkout creates a local `Order` row; the "payment" step is a simulated success screen,
  as in the Flutter app.
- Signup calls `POST /users/add` for realism, then stores the returned user locally and logs the
  user in via a local session (DummyJSON cannot authenticate users it did not seed).
- Product data: network as source of truth, Room as cache (offline-first for lists already seen).
- Keep the Ktor base URL and endpoints in a single `NetworkConfig`/`ApiRoutes` object so the
  backend can be swapped (e.g. a self-hosted Medusa/Saleor/Vendure) without touching domain or UI.

## Architecture rules

Layers (Android recommended architecture), inside a **feature-oriented** package layout:

```
com.android.shopsphere
├── app/                 Application, Koin modules, MainActivity, root NavHost
├── core/
│   ├── designsystem/    theme (Poppins, colors, shapes), reusable composables
│   ├── network/         Ktor HttpClient factory, ApiRoutes, auth interceptor, error mapping
│   ├── database/        Room database, shared DAOs/entities
│   ├── datastore/       preferences wrappers
│   ├── common/          Result/AppError types, dispatchers provider, formatters, validators
│   └── navigation/      type-safe route definitions shared across features
└── feature/
    ├── onboarding/  auth/  home/  store/  product/  cart/  checkout/  order/  wishlist/  profile/  settings/
        └── each: data/ (remote dto + api, local entity + dao, repository impl, mappers)
                  domain/ (models, repository interface, use cases)
                  ui/ (screen, components, ViewModel, UiState/UiEvent)
```

- **UI layer**: `Screen` composable is stateless and takes `UiState` + event lambdas; a thin
  `Route` composable wires the ViewModel. Collect with `collectAsStateWithLifecycle()`.
- **ViewModel**: exposes a single immutable `StateFlow<UiState>` (sealed or data class with
  `isLoading`/`error`), handles `UiEvent`s, never references Android UI classes or Context.
  Use `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initial)` for derived flows.
- **Domain layer**: pure Kotlin. Models, repository interfaces, and single-responsibility use cases
  (`operator fun invoke`). No Android/Ktor/Room imports.
- **Data layer**: repository implementations own the network/local decision; DTOs and Room entities
  never leak above the data layer (map to domain models). Wrap failures into a typed `AppError`
  (Network, Http(code), Serialization, Unauthorized, Unknown) via a `Result`-like sealed type.
- **DI**: Koin modules per layer/feature; depend on interfaces; inject dispatchers for testability.
- **Navigation**: `@Serializable` route objects/classes, one `NavHost` at the root, nested graphs
  per feature, bottom bar for Home/Store/Wishlist/Profile.
- **UDF**: state flows down, events flow up. No two-way bindings, no mutable state passed to children.
- **Performance**: stable/immutable UiState, `key`s in lazy lists, `remember`/`derivedStateOf`
  where needed, avoid heavy work in composition, use `LazyVerticalGrid` for product grids.
- **Responsiveness**: use `WindowSizeClass` for grid column counts and layout changes.
- **SOLID / composition over inheritance**: small composables, no base classes for screens or
  ViewModels; extract shared behaviour into functions, use cases, or delegates.

## Coding conventions

- Official Kotlin style; `@Composable` functions in PascalCase; previews for every reusable
  composable (`@Preview` light + dark).
- Strings in `res/values/strings.xml`, dimensions as `Dp` constants in the design system.
- No `!!`, no `GlobalScope`, no `runBlocking` in production code, no `LiveData`.
- Every public use case, repository, and ViewModel gets a unit test; critical screens get a
  Compose UI test. Fake repositories over mocks when simple.
- Handle loading, empty, error, and success explicitly in every screen with data.
- Commit messages: imperative, feature-scoped, e.g. `feat(product): add details screen`.

## Commands

```bash
./gradlew assembleDebug                 # build
./gradlew testDebugUnitTest             # unit tests
./gradlew connectedDebugAndroidTest     # instrumented/Compose UI tests (device/emulator needed)
./gradlew lint                          # Android lint
```

## Decision log

- 2026-11-04: Backend = DummyJSON (read-only + auth); cart/wishlist/orders/addresses persisted locally.
- 2026-11-04: DI = Koin (replaces Hilt from the original README).

## Progress log

- 2026-11-04 — Foundation + splash: version catalog (Kotlin 2.4.21, Compose BOM 2026.09.00, Koin 4.2.2,
  Navigation 2.10.2, DataStore 1.3.0, core-splashscreen 1.2.0), Poppins fonts + brand colors in
  `core/designsystem/theme`, type-safe routes in `core/navigation`, one Koin module in `di/`,
  `UserPreferencesDataSource` (DataStore), splash feature (system splash theme
  `Theme.ShopSphere.Starting` + Compose `SplashScreen` with fade/scale, `SplashViewModel` reads
  the logged-in flag directly → `StartDestination`). Onboarding and Home are placeholder screens.
  Next: onboarding pager (3 pages, dots, skip/next) → login.
- 2026-11-29 — Onboarding: `feature/onboarding/ui` (`OnboardingRoute`/`OnboardingScreen` with
  `HorizontalPager`, expanding-dots indicator, skip + round next button; `OnboardingViewModel` owns
  `currentPage`/`isCompleted` and handles `OnboardingUiEvent`s). GIFs from the Flutter app live in
  `res/drawable-nodpi/onboarding_*.gif` and play through Coil 3.6.3 (`coil-compose` + `coil-gif`).
  `UserPreferencesDataSource` gained `isOnboardingCompleted`; splash now resolves
  HOME (logged in) → LOGIN (onboarding seen) → ONBOARDING (first launch). Added
  `ShopSphereDimens`, `LoginRoute` + placeholder `LoginScreen` in `feature/auth/ui`.
  Next: login screen.

## Scope discipline + SOLID/MVVM (user preference, both apply)

Non-negotiable for every feature: MVVM with UDF (stateless Screen + thin Route + ViewModel
exposing one immutable `StateFlow<UiState>`) and SOLID (one responsibility per class, depend on
interfaces at layer boundaries, constructor injection via Koin, fakes substitutable in tests).

Within that, create only the classes the current feature needs. Do not add repositories, use cases,
or extra Koin modules speculatively. Introduce a layer at the point it earns its place:
- Repository: when a data source is consumed by more than one ViewModel, or combines
  network + local data (products, session once login/logout exist).
- Use case: when logic is multi-step or shared across ViewModels (e.g. add to cart + recalc totals).
- Separate Koin module: when a feature has several definitions of its own.
The user asked for this after the splash step over-built; keep the patterns, drop the speculation.

## Comment style (user preference)

Add short `//` comments above meaningful statements explaining what the line does and why
(e.g. "// `single` = one shared instance for the whole app"). This is a learning project: favour
explaining Compose/Kotlin/Android concepts at the point of use over terse code. Keep each comment
to one or two lines; use KDoc only for public API that benefits from it.
