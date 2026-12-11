# Build log

Date: 2026-12-10. Milestone A0 (shell + vertical slice). Project: `android/` (Kotlin, Jetpack Compose, min SDK 29).

IMPORTANT: nothing here has been compiled or run. This workspace has no Android SDK, and the Gradle and Android repositories are blocked. The code was read through by hand. Open `android/` in Android Studio, let it sync, then run the app and the unit tests. Expect small fixes on the first build.

| ID | screen | status | what is missing / notes |
| --- | --- | --- | --- |
| S01 | Home page | partial | clock block (time, date), 4x6 grid with seed icons, handle, search pill, dock. No drag, no edit mode, no widgets, no multiple pages, no landscape/foldable layout. States done: loading (empty grid), filled. |
| S03 | Dock | partial | one fixed row from the user's default phone, messages, browser and camera apps, found by intent. No editing. |
| S04 | App page | partial | category tabs, grid, loading skeleton, empty category message. Most apps appear under "Other" until A3 (smart sorting). No folders, no hide, no search field. |
| S02, S05 to S23 | other screens | not started | stubs only in the plan. |

Done in code (not yet run):
- `GridEngine` (pure Kotlin): bounds, overlap, first free spot, place, move, resize, remove, reflow with a "dropped items" result. 13 unit tests written in `GridEngineTest`; expectations traced by hand, not executed.
- Data layer behind an interface (`HomeRepository`), in-memory for now, so the Room version (A1) changes no screen code.
- `AppRepository` via `LauncherApps` (no QUERY_ALL_PACKAGES), package change callbacks, launch, default dock apps by intent.
- Icon cache: bounded LRU, drawn off the main thread.
- Theme from `design/` tokens; added a `hairline` token. No raw colours or dp values in components (one launcher icon colour pair lives in `colors.xml`).
- Back never leaves the launcher; Home returns to the home page; swipe up or the handle opens the app page.

Harder than expected / decisions:
- Without a compiler the risk is typos and API drift. The riskiest spots are `LauncherApps.Callback` overrides and Compose imports.
- Android 10 has no real-time blur, so the glass look is not in A0.
- Category titles are in code (`AppCategory`); move to strings.xml when translations start.
- Screenshots for replica-diff (`clone-screens/`) are NOT taken: no emulator here.

Next: build and run in Android Studio, fix compile errors, then A1 (drag and drop, folders, pages, Room).
