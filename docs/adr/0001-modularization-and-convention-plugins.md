# ADR 0001: Modularize by layer and feature, share build logic with convention plugins

**Status:** accepted

## Context

A single-module app compiles everything on every change, lets any class reach any other, and makes ownership
unclear once several people work on it.

## Decision

Split into `app`, `feature:*` and `core:*` modules. Features depend only on `core`, never on each other.
Cross-module contracts (repository and platform service interfaces) live in `core:domain`; implementations live
in `core:data`. Shared Gradle configuration lives in `build-logic/` as convention plugins
(`enterprise.android.library`, `.feature`, `.compose`, `.hilt`, `.jvm.library`, `.application`), and all versions
in `gradle/libs.versions.toml`.

## Consequences

- Faster incremental builds and better build caching, because a change rebuilds only the affected modules.
- Illegal dependencies fail at configuration time instead of in code review.
- A new module is a ten-line build file. The cost is more modules to navigate and a small amount of convention-plugin code to maintain.
- Hilt needs every module that contributes bindings on the app's classpath, so `core:data` re-exports its dependencies with `api`.
