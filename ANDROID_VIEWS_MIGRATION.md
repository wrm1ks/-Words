# Migration to classic Android Views

Target architecture: Kotlin + Android Views + XML layouts. No WebView.

## Safety rules
- Keep `native/android-compose` unchanged as the working fallback.
- Preserve `applicationId` (`com.pryatkiwords.mobile`) so existing installs can receive updates when signing keys match.
- Preserve the existing `GameState`, `GameCatalog`, `GameEngine`, `GameEngineAdvanced`, `GameFeatures`, `GameWorlds`, JSON storage format, and `catalog.json`.
- Do not remove Compose dependencies until every Compose screen and helper has been migrated and the app builds and passes a screen-by-screen check.
- Do not change signing configuration or release key.

## Migration phases
1. [Done] Extract screen-independent models/catalog (`GameModels.kt`), persistence and save import/export (`GameStorage.kt`), and feature progression/reward logic (`GameFeatureLogic.kt`) into UI-independent Kotlin files. `GameCore.kt` now contains the core game engine and advanced level engine.
2. [In progress] Extract adventure world models/reward rules into `GameWorldLogic.kt`; replace the launcher with an XML + Android Views home/gameplay flow. Keep the remaining Compose-only screens reachable through `LegacyComposeActivity` until each is migrated.
3. Migrate screens one at a time: Home, Play, Profile, Collection, Shop, Winter Shop, Achievements, Chests, Features, Roulette, Worlds, Word Book, Daily Calendar, and New Year Event.
4. Recreate custom artwork and animations using Android Views, Drawable/Canvas, and ValueAnimator where needed.
5. Remove Compose plugins and dependencies only after no Compose imports or composables remain.
6. Build a signed APK, verify package/version/SDK/ABIs/signature, and regression-check saved progress and every screen.

## Current baseline
The source of truth for the migration is the `native/android-compose` branch at the point this branch was created. The existing Compose implementation remains available there as a fallback.
