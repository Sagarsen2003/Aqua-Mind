<div align="center">

<img src="./docs/Aquamind.png" alt="Aquamind logo" width="88" />

# AQUAMIND

**Log water in one tap, set reminders and see your week at a glance.**

Aquamind is a native Android water tracker. Choose a glass size, set a daily goal and keep your drink history on your phone. Tracking works offline without an account.

### [Download Aquamind 2.1.0 for Android](https://github.com/Sagarsen2003/Aqua-Mind/raw/refs/heads/main/apk/Aquamind-2.1.0.apk)

[![Download APK](https://img.shields.io/badge/Download_APK-2.1.0-105FDC?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Sagarsen2003/Aqua-Mind/raw/refs/heads/main/apk/Aquamind-2.1.0.apk)
[![Android 7.0 and later](https://img.shields.io/badge/Android-7.0%2B-060B14?style=for-the-badge&logo=android&logoColor=3DDC84)](./app/build.gradle.kts)
[![Java 17](https://img.shields.io/badge/Java-17-060B14?style=for-the-badge&logo=openjdk&logoColor=FFAD47)](./app/build.gradle.kts)
[![SQLite](https://img.shields.io/badge/SQLite-Local-060B14?style=for-the-badge&logo=sqlite&logoColor=38BDF8)](./app/src/main/java/com/example/aquamind/DatabaseHelper.java)
[![Gradle 8.13](https://img.shields.io/badge/Gradle-8.13-060B14?style=for-the-badge&logo=gradle&logoColor=17CBE6)](./gradle/wrapper/gradle-wrapper.properties)

**[Sagar Sengupta](https://github.com/Sagarsen2003)** · Creator and maintainer &nbsp; | &nbsp; **[OpenAI Codex](https://github.com/codex)** · AI coding agent

[Our contributions](#contributors) · [Dark mode](#dark-mode) · [Build from source](#getting-started)

</div>

---

## Log your first drink

[Download the APK](https://github.com/Sagarsen2003/Aqua-Mind/raw/refs/heads/main/apk/Aquamind-2.1.0.apk) on a phone running Android 7.0 or later. Open the file and choose **Install** or **Update**. You can check the download against the [SHA-256 checksum](./apk/Aquamind-2.1.0.apk.sha256).

Open **Today** and tap **250 ml** under **Quick add**. With the default 2,000 ml goal, the app now shows 1,750 ml left. If you tapped the wrong size, open the entry in **Today’s log** to change or delete it.

<table>
  <tr>
    <th width="50%">Today</th>
    <th width="50%">History</th>
  </tr>
  <tr>
    <td align="center"><img src="./docs/Today.png" width="280" alt="Today showing 1,250 ml logged, 750 ml left and four quick-add sizes" /></td>
    <td align="center"><img src="./docs/History.png" width="280" alt="Weekly chart with three goals met and the selected day’s drink log" /></td>
  </tr>
  <tr>
    <td>Tap a glass or bottle to log it. Choose <strong>Add custom amount</strong> for a different serving.</td>
    <td>Use the arrows to browse weeks. Tap a day to see its drinks and times. A check marks each completed goal.</td>
  </tr>
</table>

The screenshots use sample entries. A fresh install starts with an empty log.

## Dark mode

Open **Settings → Appearance** and choose **System**, **Light** or **Dark**. System follows your phone’s theme by default. Light and Dark keep your choice when you reopen the app.

<table>
  <tr>
    <th width="50%">Today at night</th>
    <th width="50%">Appearance settings</th>
  </tr>
  <tr>
    <td align="center"><img src="./docs/TodayDark.png" width="280" alt="Daily progress over a moonlit sea, with quick-add controls below" /></td>
    <td align="center"><img src="./docs/SettingsDark.png" width="280" alt="Settings with Dark selected beside System and Light" /></td>
  </tr>
</table>

The same theme applies to [History](./docs/HistoryDark.png), the [Guide](./docs/GuideDark.png), and the controls for entering drinks and setting reminders.

## Make it your own

| What you want to do | Where to go | How it works |
| --- | --- | --- |
| Log your usual glass | **Settings → My glass** | Replace the 250 ml shortcut with your own serving size. The other default sizes are 150, 350 and 500 ml. |
| Change your target | **Today → pencil icon** | Edit the daily goal. Earlier logged days keep their own targets. |
| Record another drink after reaching your goal | **Today → Quick add** | The progress bar stops at 100%. The log keeps the full amount. |
| Correct an older entry | **History → day → drink** | Edit the amount or confirm deletion. The daily and weekly totals update together. |
| Set a reminder schedule | **Settings → Reminders** | Turn on water reminders, allow notifications and choose a start time, stop time and interval. |
| Review a goal estimate | **Settings → Personal estimate** | Enter height and weight. The estimate only changes your target if you choose to apply it. |

<table>
  <tr>
    <th width="50%">Guide</th>
    <th width="50%">Settings</th>
  </tr>
  <tr>
    <td align="center"><img src="./docs/Guide.png" width="280" alt="Hydration guide with offline reading cards" /></td>
    <td align="center"><img src="./docs/Settings.png" width="280" alt="Theme choices, daily goal, glass size and reminder schedule" /></td>
  </tr>
  <tr>
    <td>Read offline tips or open the <a href="https://www.cdc.gov/healthy-weight-growth/water-healthy-drinks/index.html">CDC</a> and <a href="https://www.nhs.uk/live-well/eat-well/food-guidelines-and-food-labels/water-drinks-nutrition/">NHS</a> resources in your browser.</td>
    <td>Adjust your goal and reminder times independently. The personal estimate is a rough tracking aid. Follow any fluid limits set by your clinician.</td>
  </tr>
</table>

### How reminders work

Reminders start turned off. Once enabled, they follow your phone’s local time. Choose an interval of **30, 60, 90, 120, 180 or 240 minutes** within a single day.

For example, an 8 AM start, 10 PM stop and 60-minute interval schedules the last reminder for 9 PM. Reminders pause once you reach your goal. Android may delay delivery to save battery. Aquamind restores the schedule after a restart or a clock change.

---

## Data and updates

**Storage.** Aquamind saves drinks in SQLite and settings in Android shared preferences. The app requests no internet permission. Android system backup may include app data, depending on device settings.

**Installation.** The 2.1.0 APK has debugging disabled and uses the same Android development signing key as the 2.0 and 2.0.1 downloads. Choose **Update** to keep your existing log and settings. If Android reports a signing conflict, keep the existing installation. Uninstalling can erase local history.

**Version 1 upgrades.** Aquamind keeps the application ID `com.example.aquamind`, the existing preferences and the `water_database` database. Each drink now has its own ID, so taps within the same second stay separate. If an old daily total exceeds the sum of the saved entries, the difference appears as **Imported total** without a made-up time.

## Project guide

| File | Purpose |
| --- | --- |
| [MainActivity.java](./app/src/main/java/com/example/aquamind/MainActivity.java) | Navigation, daily logging, weekly charts, guide and settings |
| [Ui.java](./app/src/main/java/com/example/aquamind/Ui.java) and [Artwork.java](./app/src/main/java/com/example/aquamind/Artwork.java) | Reusable controls, dialogs, icons and illustrations |
| [DatabaseHelper.java](./app/src/main/java/com/example/aquamind/DatabaseHelper.java) | SQLite tables, upgrades, drink corrections and daily totals |
| [Profile.java](./app/src/main/java/com/example/aquamind/Profile.java) | Theme preference, serving sizes, reminder intervals and goal estimate |
| [Light palette](./app/src/main/res/values/colors.xml) and [dark palette](./app/src/main/res/values-night/colors.xml) | Colors for text, navigation, cards, buttons and weekly charts |
| [Notify.java](./app/src/main/java/com/example/aquamind/Notify.java) and [AndroidManifest.xml](./app/src/main/AndroidManifest.xml) | Alarm scheduling, notifications, permissions and restart handling |
| [TrackerTest.java](./app/src/test/java/com/example/aquamind/TrackerTest.java) | Robolectric tests for logging, migration, reminders, navigation and screen previews |

## Getting started

### Prerequisites

- JDK 17
- Android SDK Platform 36 and Build Tools 35.0.0
- Android Studio or a command line with `ANDROID_HOME` set to the SDK directory

The repository includes the Gradle wrapper. The first build needs internet access to download dependencies.

### Build on Windows

```powershell
git clone https://github.com/Sagarsen2003/Aqua-Mind.git
Set-Location Aqua-Mind
.\gradlew.bat assembleDebug
```

<details>
<summary><strong>Build on macOS or Linux</strong></summary>

```bash
git clone https://github.com/Sagarsen2003/Aqua-Mind.git
cd Aqua-Mind
./gradlew assembleDebug
```

</details>

The debug APK appears at `app/build/outputs/apk/debug/app-debug.apk`. A local build uses your own debug key, so it may not install over the downloadable APK.

### Tests and lint

```powershell
.\gradlew.bat testDebugUnitTest lintDebug
```

Use `./gradlew` on macOS or Linux. The Robolectric tests run on the JVM and write sample previews to `app/build/previews/`.

---

## Contributors

<table>
  <tr>
    <th width="50%" align="center">
      <a href="https://github.com/Sagarsen2003"><img src="https://avatars.githubusercontent.com/u/159613034?s=160" width="76" alt="Sagar Sengupta" /><br />Sagar Sengupta</a><br />
      Creator and maintainer
    </th>
    <th width="50%" align="center">
      <a href="https://github.com/codex"><img src="https://avatars.githubusercontent.com/u/267193182?s=160" width="76" alt="OpenAI Codex" /><br />OpenAI Codex</a><br />
      AI coding agent
    </th>
  </tr>
  <tr>
    <td valign="top">Built the <a href="https://github.com/Sagarsen2003/Aqua-Mind/commit/3f2b780e2ad01f84c11dbc03f1fff3490883cce8">original Android app</a> with water logging, personal goals and weekly reports. Directed the redesign, dark mode and APK distribution.</td>
    <td valign="top">Implemented the <a href="https://github.com/Sagarsen2003/Aqua-Mind/commit/a827ec0a5c3cd3145d77e563d599ae31482682d8">version 2 redesign</a>, history migration, reminders, artwork, dark mode and automated tests. Prepared the APK and documentation.</td>
  </tr>
  <tr>
    <td align="center"><a href="https://github.com/Sagarsen2003/Aqua-Mind/commits/main/?author=Sagarsen2003">Sagar’s commits</a></td>
    <td align="center"><a href="https://github.com/Sagarsen2003/Aqua-Mind/compare/a008764...c6d556e">Codex’s version 2 changes</a></td>
  </tr>
</table>

[GitHub contributions](https://github.com/Sagarsen2003/Aqua-Mind/graphs/contributors) · [Download APK](https://github.com/Sagarsen2003/Aqua-Mind/raw/refs/heads/main/apk/Aquamind-2.1.0.apk)
