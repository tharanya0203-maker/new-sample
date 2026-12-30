# FoodPrep — Emergency Food Preparation & Readiness

Native Android application built with **Kotlin**, **Jetpack Compose (Material 3)**, **SQLite**, and **DataStore Preferences** using a clean MVVM + layered architecture.

## Features
- **Readiness Dashboard**: Animated radial Canvas gauge scoring household preparedness across food calories (40%), potable water (30%), checklist completion (20%), and shelf freshness (10%), plus live FIFO rotation priority queue.
- **Emergency Pantry Inventory**: Full CRUD backed by SQLite with search, category/status filters, FIFO/calorie/name/quantity sorting, inline quantity steppers, Android date picker, expiry presets, and no-cook indicators.
- **Water Reserve Tracker**: Track jugs, bottled cases, drums, and pouches with potability status, retreatment cycle reminders, one-tap "Mark Treated", and Metric/Imperial display.
- **Offline Meal Plans & Ration Calculator**: Built-in emergency recipes (No-Cook, Cold Soak, Boil-Only, Single-Burner) automatically matched against your real pantry stock, plus a multi-day calorie/water/macro planner.
- **Preparedness Kit Checklists**: Categorized checklists (Power & Cooking, Water Purification, Food Safety, First Aid, 72-Hour Go-Bag) with custom item support.
- **Settings, Notifications & Backup**: Household profile persisted in DataStore, native Android expiry summary notifications (`POST_NOTIFICATIONS`), JSON backup export & plain-text report sharing, and a persistent rotation history log.

## Project Structure (`app/src/main/java/com/foodprep/readiness/`)
- `domain/` — Pure Kotlin models, repository interfaces, and business-logic use cases (`CalculateReadinessUseCase`, `ExpiryAlertUseCase`, `RationPlannerUseCase`)
- `data/` — `FoodPrepDbHelper` (SQLite), `SeedData`, `SettingsDataStore`, repository implementations, and `InventoryBackupManager`
- `di/` — `AppContainer` manual dependency injection
- `notifications/` — `ExpiryNotificationHelper` (`NotificationChannel` + summary alerts)
- `ui/` — Material 3 theme, custom Canvas gauge, Compose screens, sheets, navigation, and `FoodPrepViewModel`

## Build & Test
```powershell
cd C:\foodnew\Common-Template\Source-Code
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
.\gradlew.bat testDebugUnitTest assembleDebug
```

Debug APK output: `app/build/outputs/apk/debug/app-debug.apk`
