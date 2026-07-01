# Bill Tracker

A simple, fully offline Android app for tracking recurring monthly bills against
a custom billing cycle that runs from the **25th of one month to the 25th of the
next** (not a calendar month).

No accounts, no cloud, no analytics — everything lives in a local Room database
on the device.

---

## Tech stack

| Concern            | Choice                                         |
|---------------------|------------------------------------------------|
| Language             | Kotlin                                        |
| UI                    | Jetpack Compose + Material 3                 |
| Navigation            | Navigation-Compose (single Activity)         |
| Local storage         | Room (SQLite)                                |
| Background scheduling | WorkManager (daily periodic worker)          |
| Min / Target / Compile SDK | 26 / 34 / 34                          |

## How the billing cycle works

`domain/BillingCycle.kt` contains the only date maths in the app:

- `cycleStart(today)` — the 25th of the current month if `today >= 25`,
  otherwise the 25th of the *previous* month.
- `cycleEnd(today)` — `cycleStart(today) + 1 month`.
- `isResetRequired(lastReset, today)` — true if the bill's last reset predates
  the current cycle's start.

Because the 25th exists in every month (including February), there are no
leap-year or short-month edge cases at the cycle boundary itself.

## How the automatic reset works (defence in depth)

Two independent mechanisms both call the same idempotent SQL update
(`BillDao.resetForCycle`), so a missed one doesn't lose the reset:

1. **On every app launch** — `BillViewModel.init` calls
   `repository.applyCycleResetIfNeeded()` immediately.
2. **Daily background check** — `ResetWorker`, scheduled by WorkManager as a
   once-a-day `PeriodicWorkRequest` from `BillTrackerApplication.onCreate()`.
   WorkManager persists this schedule across reboots (via
   `RECEIVE_BOOT_COMPLETED`), so it still fires even if the phone was off
   across the 25th.

The reset only touches bills whose `lastResetDate` is older than the current
cycle's start, so:
- Bills already reset this cycle are left untouched (a bill you just paid
  won't be un-paid by a redundant check).
- If the app isn't opened for several months, all the missed cycles collapse
  into a single reset the next time it runs.

## Project structure

```
app/src/main/java/dev/ben/billtracker/
├── data/            Room entity, DAO, database, repository
├── domain/          Pure billing-cycle / totals / reset logic (unit tested)
├── work/            ResetWorker (WorkManager background reset)
├── ui/
│   ├── theme/       Compose Material 3 theme (black + red)
│   ├── screens/     Home, Add/Edit, Manage bills, Settings
│   └── navigation/  Nav graph + routes
├── BillTrackerApplication.kt
└── MainActivity.kt
```

## Building the app

**Recommended: Android Studio**

1. Open Android Studio (Koala/2024.1 or newer recommended).
2. `File → Open...` and select the `BillTracker` project folder.
3. Let Gradle sync — Studio will download the Gradle distribution specified
   in `gradle/wrapper/gradle-wrapper.properties` (8.7) and all dependencies
   automatically.
4. Run ▶ on a device or emulator running API 26+.

**Command line**, if you have Gradle installed locally:

```bash
cd BillTracker
gradle wrapper          # generates gradlew / gradlew.bat + wrapper jar once
./gradlew assembleDebug  # APK at app/build/outputs/apk/debug/app-debug.apk
./gradlew test           # runs the unit test suite below
```

## App icon

Solid black background with a red (`#D32F2F`) £ symbol, generated at every
required density (`mdpi` → `xxxhdpi`) as both legacy PNG launcher icons and an
adaptive icon (API 26+, black vector background + red £ foreground layer). A
512×512 preview is included at the project root (`ic_launcher-playstore.png`).

## Unit tests

`app/src/test/java/dev/ben/billtracker/`:

- **`BillingCycleTest`** — cycle start/end for dates before/on/after the 25th,
  year boundaries, leap and non-leap February.
- **`BillMathTest`** — total / paid / remaining, including the spec's own
  example (Rent £500 + Phone £40 + Electric £80 = £620 total; £120 remaining
  after paying Rent) and inactive-bill exclusion.
- **`ResetLogicTest`** — bills return to unpaid after the cycle rolls over,
  untouched mid-cycle, and multiple missed cycles collapsing into one reset.

Run them with `./gradlew test` or via Android Studio's test runner (right-click
the `test` source set → *Run Tests*).

## Data safety notes

- All data is stored on-device only, via Room, in the app's private storage.
- Auto-backup is enabled (`android:allowBackup="true"`) with explicit rules
  (`backup_rules.xml`, `data_extraction_rules.xml`) so the database is
  included in Android's built-in device-to-device / cloud backup — useful if
  you get a new phone — without adding any app-managed cloud sync.
- Deleting a bill requires an explicit confirmation dialog.
