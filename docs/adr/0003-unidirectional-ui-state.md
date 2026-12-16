# ADR 0003: Unidirectional UI state with stateless screens

**Status:** accepted

## Context

UI logic mixed into Composables is hard to test and preview, and state spread across several flows leads to
inconsistent screens.

## Decision

Each screen has a ViewModel that exposes one immutable `StateFlow<UiState>`, accepts events through `onEvent`
(or small intent methods), and emits one-off messages (snackbars) on a separate buffered `Flow`. A `*Route`
composable connects the ViewModel to a stateless `*Screen` that takes state and event callbacks only.
State is derived with `combine(...).stateIn(WhileSubscribed(5s))` so upstream work stops when the screen is gone.

## Consequences

- ViewModels are tested on the JVM with fakes and Turbine; screens are tested with the Compose test rule and no Hilt.
- Previews are one-liners because screens need no ViewModel.
- Slightly more boilerplate per screen than writing state inline. The consistency is worth it past two or three screens.
