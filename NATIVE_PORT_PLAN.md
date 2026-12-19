# Pryatki Words Mobile — native migration

This branch is the native Android rewrite. The browser game on main remains unchanged.

## Technology
- Kotlin
- Jetpack Compose
- Android local persistence (DataStore/Room to be selected during the save migration)
- Native Android APIs for haptics, notifications, and lifecycle

## Migration order
1. Native visual foundation and navigation.
2. Port the word-level catalogue and core round logic.
3. Port player state, economy, XP, streaks, hints, bonuses, and progression.
4. Port pets, frames, frame effects, titles, achievements, chests, roulette, missions, daily rewards, and seasonal shop.
5. Add robust import/export and one-time migration from the browser save format.
6. Test on a real Android device and publish signed release APK/AAB.

## Compatibility rules
- Preserve existing level, pet, frame, achievement, and item IDs.
- Never overwrite an existing browser save during migration.
- Keep the browser edition independent and operational.
- Do not claim a feature is migrated until its native implementation and save behavior are tested.
