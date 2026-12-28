# Aquamind

Aquamind is a native Android water tracker. Log a drink, see how much remains toward your daily goal, and review past weeks. The tracker works offline without an account.

<p align="center">
  <img src="docs/Today.png" width="23%" alt="Today with illustrated drink sizes">
  <img src="docs/History.png" width="23%" alt="Weekly progress and drink history">
  <img src="docs/Guide.png" width="23%" alt="Hydration guide">
  <img src="docs/Settings.png" width="23%" alt="Goals, reminder times and profile">
</p>

These previews use sample entries. A fresh install starts with an empty log.

## Using the app

- **Today** — Tap an illustrated serving or enter a custom amount in millilitres. Tap a log entry to edit or delete it. The tracker keeps the full amount if you go over your goal.
- **History** — Browse Monday through Sunday with the week arrows. Pick a day to see amounts and times. A check marks each completed goal. The bars show progress toward each day’s own goal.
- **Guide** — Read practical hydration tips offline or open the [CDC](https://www.cdc.gov/healthy-weight-growth/water-healthy-drinks/index.html) and [NHS](https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/water-drinks-nutrition/) resources in your browser.
- **Settings** — Change your goal and quick-add glass, set height and weight, and optionally apply the original app’s rough estimate. The estimate is a tracking aid. Individual needs vary, and any clinician-prescribed fluid limits take priority.

Reminders are opt-in. Allow notifications and choose a start time, stop time and interval. The schedule uses local time, excludes the stop time and pauses after the daily goal is met. Android can delay alarms to save power. Rebooting or changing the clock restores the schedule.

## Build and test

Use JDK 17, Android SDK platform 36 and Build Tools 35.0.0. Open this directory in Android Studio or configure `ANDROID_HOME` and run the wrapper. The first build needs network access for dependencies.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest lintDebug
```

On macOS or Linux use `./gradlew` with the same tasks. The APK is at `app/build/outputs/apk/debug/app-debug.apk`. The minimum supported version is Android 7.0 (API 24). Robolectric tests run on the JVM and write sample-data previews to `app/build/previews/`.

## Upgrading from version 1

Version 2 retains the application ID `com.example.aquamind`, the preference file, and the SQLite database `water_database`. Android requires the original signing key for an in-place upgrade. A debug APK signed with another key cannot update that installation. Uninstalling can erase local history.

Schema version 2 gives each drink its own ID, including drinks logged within the same second. If a version 1 daily total is higher than the sum of its saved entries, the difference appears as an imported entry without a timestamp. History is grouped by the local date on which each drink was logged.

Aquamind uses SQLite and shared preferences on the device. The app requests no internet permission. Android system backup can include app data depending on device settings.
