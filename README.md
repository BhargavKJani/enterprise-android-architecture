# Enterprise Android Architecture

[![CI](https://github.com/BhargavKJani/enterprise-android-architecture/actions/workflows/ci.yml/badge.svg)](https://github.com/BhargavKJani/enterprise-android-architecture/actions/workflows/ci.yml)
[![Instrumented tests](https://github.com/BhargavKJani/enterprise-android-architecture/actions/workflows/instrumented.yml/badge.svg)](https://github.com/BhargavKJani/enterprise-android-architecture/actions/workflows/instrumented.yml)

A reference Android app (a spaceflight news reader) built the way a larger team would build it:
**modularized**, **Jetpack Compose**, **offline-first**, **tested at every layer**, and shipped through **GitHub Actions CI/CD**.

The product is deliberately small. The point is the structure around it, which you can copy for a real app.

## Architecture at a glance

```mermaid
graph TD
  app[":app"] --> feed[":feature:feed"]
  app --> bookmarks[":feature:bookmarks"]
  app --> article[":feature:article"]
  app --> data[":core:data"]

  feed --> ui[":core:ui"]
  bookmarks --> ui
  article --> ui
  feed --> domain[":core:domain"]
  bookmarks --> domain
  article --> domain

  ui --> designsystem[":core:designsystem"]
  ui --> model[":core:model"]
  domain --> model

  data --> domain
  data --> database[":core:database"]
  data --> network[":core:network"]
  data --> common[":core:common"]
```

| Module | Responsibility | Depends on |
| --- | --- | --- |
| `:app` | Application class, navigation shell, DI wiring, signing and release config | features, `core:data` |
| `:feature:*` | One screen per module: ViewModel, state, stateless Composable, nav entry | `core:domain`, `core:ui`, `core:designsystem` |
| `:core:domain` | Use cases and the interfaces the data layer implements (`ArticleRepository`, `NetworkMonitor`, `SyncManager`) | `core:model` |
| `:core:data` | Offline-first repository, mappers, WorkManager sync, connectivity monitor | `database`, `network`, `domain` |
| `:core:database` | Room database, entities, DAOs | none |
| `:core:network` | Retrofit API, DTOs, JSON config | none |
| `:core:model` | Pure Kotlin domain models | none |
| `:core:common` | Dispatchers, clock, `suspendRunCatching` | none |
| `:core:designsystem` | Theme, spacing, icons | none |
| `:core:ui` | Reusable Composables (`ArticleCard`, empty/loading/offline states) | `designsystem`, `model` |
| `:core:testing` | Fakes, `MainDispatcherRule`, test data | `domain`, `network`, `model` |

Rules the project follows (the convention plugins make the right thing the default):

- Feature modules see only `core` modules, never each other. The `enterprise.android.feature` convention plugin adds exactly those dependencies, and the PR template asks reviewers to reject feature-to-feature imports.
- Only `:core:data` knows both Room and Retrofit. Features depend on interfaces in `:core:domain`.
- Dependency versions live in one place, `gradle/libs.versions.toml`. Shared build logic lives in `build-logic/` as convention plugins, so a module's `build.gradle.kts` is usually under 15 lines.

## Offline-first data flow

```
UI  <--  ViewModel  <--  UseCase  <--  Repository  <--  Room (single source of truth)
                                           |
                                      refresh() ---> Retrofit ---> server
```

- **Reads never touch the network.** Every screen streams from Room, so the app opens instantly and works on a plane.
- **`refresh()` writes into Room**, which re-emits to every collector. Pull-to-refresh, app start and the background job all use the same path.
- **Bookmarks live in their own table** with no foreign key, so a sync can never overwrite or delete something the user created. Cache pruning (30 days) skips bookmarked articles.
- **Failures degrade, they don't blank the screen.** A failed refresh shows a snackbar and keeps the cached list; an offline banner appears while there is no connection.
- **Background sync** runs every 6 hours through WorkManager (network required, battery not low, exponential backoff, 3 attempts).
- **A bad record doesn't fail a sync.** Rows whose timestamp can't be parsed are skipped.
- `fallbackToDestructiveMigration()` is intentionally not used, because bookmarks are user data. Schema changes need a `Migration` and a committed schema JSON (`core/database/schemas/`).

## UI architecture

Each screen is split in three, so UI logic is easy to test and preview:

1. **ViewModel** exposes one immutable `StateFlow<UiState>` plus a `Flow` of one-off messages, and takes events (`onEvent`).
2. **`*Route`** composable wires the ViewModel to the screen with `collectAsStateWithLifecycle`.
3. **`*Screen`** composable is stateless: state in, events out. This is what Compose tests and `@Preview`s use.

## Tech stack

Kotlin 2.0, Jetpack Compose + Material 3, Hilt (KSP), Room, Retrofit + kotlinx.serialization, WorkManager, Coil, Navigation Compose, Coroutines/Flow.
Quality tooling: ktlint (via Spotless), detekt, Android Lint.

## Getting started

Requirements: Android Studio (Ladybug or newer) and JDK 17.

```bash
./gradlew :app:installDebug        # run on a device or emulator
./gradlew testDebugUnitTest        # all unit tests (JVM + Robolectric)
./gradlew spotlessCheck detekt     # formatting and static analysis
./gradlew spotlessApply            # auto-format
./gradlew lintDebug                # Android Lint
./gradlew :app:connectedDebugAndroidTest   # instrumented smoke tests (needs an emulator)
```

The app talks to the free [Spaceflight News API](https://api.spaceflightnewsapi.net/v4/docs/) (no API key).
Change the base URL in `core/network/build.gradle.kts` (`NEWS_API_BASE_URL`).

## Testing strategy

| Layer | What is tested | How |
| --- | --- | --- |
| `core:common`, `core:domain` | Result helper, use cases | Plain JUnit + `runTest` |
| `core:network` | JSON parsing, query parameters, HTTP errors | OkHttp `MockWebServer` |
| `core:database` | Queries, joins, upsert keeps bookmarks, pruning, converters | Real Room in memory via Robolectric |
| `core:data` | Mappers; repository against real Room and a fake network (refresh, failure, bookmarks survive sync, pruning) | Robolectric + fakes from `core:testing` |
| `feature:*` ViewModels | State, one-off messages, events | Fakes + `MainDispatcherRule` + Turbine |
| `feature:*` screens | Rendering and interaction of the stateless screen | Compose test rule on Robolectric |
| `app` | Launch, load from a fake network, bookmark, switch tab | Hilt instrumented test (`@TestInstallIn` replaces the network binding) |

## CI/CD (GitHub Actions)

| Workflow | Trigger | What it does |
| --- | --- | --- |
| `ci.yml` | every PR, push to `main` | Gradle wrapper validation, ktlint + detekt, unit tests with a test report, Android Lint, debug build and R8 release build. A final **`CI success`** job aggregates the result: make that the one required status check. |
| `instrumented.yml` | push to `main`, nightly, manual | Emulator tests on API 30 and 34. Not a PR gate because it is slow. |
| `release.yml` | tag `v*.*.*`, manual | Runs tests, builds a signed AAB and APK, uploads the R8 mapping file, creates a GitHub Release, and uploads to the Play **internal** track (draft) if credentials exist. |
| `dependabot.yml` | weekly | Grouped dependency PRs (Kotlin + KSP move together). |

### One-time repository setup

1. **Branch protection** on `main`: require pull requests, require the `CI success` status check, require CODEOWNERS review.
2. **Environment** `production` (Settings, Environments) with required reviewers, so releases need a human approval.
3. **Secrets** for releases:

   | Secret | Value |
   | --- | --- |
   | `KEYSTORE_BASE64` | `base64 -i release.keystore` output |
   | `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD` | your signing details |
   | `PLAY_SERVICE_ACCOUNT_JSON` | optional, Play Console service account JSON |

4. Cut a release: `git tag v1.0.0 && git push origin v1.0.0`.

`versionCode` is the workflow run number and `versionName` comes from the tag, so neither is edited by hand.
Local release builds without a keystore are simply unsigned.

## Adding a feature module

1. Create `feature/<name>/build.gradle.kts` with `alias(libs.plugins.enterprise.android.feature)` and a `namespace`.
2. Add `include(":feature:<name>")` to `settings.gradle.kts`.
3. Follow the ViewModel / Route / Screen split, and expose a `NavGraphBuilder` extension for navigation.
4. Add the module to `:app` and register it in `NewsApp`.

## Known trade-offs and next steps

- The feed loads the latest 50 articles. For infinite scroll, replace `refresh()` with Paging 3 and a `RemoteMediator`; the single-source-of-truth shape stays the same.
- No crash reporting or analytics yet. Add them behind interfaces in `core:domain` so features stay unaware of the vendor.
- Screenshot tests (Roborazzi or Paparazzi) and a Kover coverage gate are good next additions to `ci.yml`.
- Dependency versions were chosen for compatibility with each other. Dependabot will keep them moving.

See `docs/adr/` for the reasoning behind the main decisions.
