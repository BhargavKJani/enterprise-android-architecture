## What and why

<!-- What does this change do, and why is it needed? Link the issue if there is one. -->

## How it was tested

- [ ] Unit tests added or updated
- [ ] `./gradlew spotlessCheck detekt testDebugUnitTest lintDebug` passes locally
- [ ] Tried on a device or emulator (UI changes: screenshots below)

## Architecture checklist

- [ ] No feature module depends on another feature module
- [ ] Data flows through the repository: UI reads from Room, only `refresh()` touches the network
- [ ] Room schema changed? Version bumped, `Migration` added, new `schemas/*.json` committed
- [ ] User-visible strings are in `strings.xml`

## Screenshots

<!-- Before / after for UI changes. -->
