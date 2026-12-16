# ADR 0002: Room is the single source of truth

**Status:** accepted

## Context

Mobile networks are slow, flaky or absent. Screens that read directly from the network need loading and error
states for every visit, and they show nothing at all when offline.

## Decision

The UI reads only from Room. The repository exposes `Flow`s backed by DAO queries; `refresh()` fetches from the
server and upserts into Room, and Room re-emits. User-created data (bookmarks) is stored in a separate table with
no foreign key to the cache, so syncing or pruning cached articles can never destroy it.

## Consequences

- The app opens with content immediately and works offline; a failed refresh never blanks the screen.
- One write path means pull-to-refresh, app start and the background job behave identically and are tested once.
- The cache can be pruned freely (30 days, bookmarks excluded) without touching user data.
- Schema changes need explicit migrations: destructive fallback is not allowed because bookmarks are user data.
- Data can be briefly stale. The 6-hour WorkManager job and refresh-on-open keep that acceptable for news.
