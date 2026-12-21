# PoolTrack

Tracks my pool entries and swims.

## Features

- Sign in with Google: entries and passes are backed up to your account and stay usable offline.
- Keep your subscription passes (PDFs), each with an expiry date or a number of entries, and a price. The PDF itself stays on the phone.
- Show the active pass at maximum brightness, so the scanner at the pool entrance can read it. The pass screen cannot be screenshotted in release builds.
- Only count a scan as an entry once you confirm the scanner accepted it. A declined scan is not counted.
- Log the distance you swam after each entry, or cancel the entry within 10 minutes.
- Browse your history as a week, month or year calendar, add a past entry, and open an entry to edit its distance or delete it.
- Get a reminder after a week without a swim, at most three in a row.

## Install

1. Open the [latest release](https://github.com/SamiPr0/PoolTrack/releases/latest) on your phone and download the `.apk` file.
2. Open it. Android asks you to allow installs from your browser or file manager; this is needed once.
3. Requires Android 10 (API 29) or newer.

Once installed, PoolTrack checks for new releases and updates itself. An update is mandatory: see [Releasing](docs/RELEASING.md).

## User stories

- As a user, I should be able to display my subscription (a PDF) on the phone screen when getting to the scanners with max brightness so that I can enter the pool.
- As a user, I should be able to see the dates when I scanned the subscription so that I can keep track of all my entries.
- As a user, I should be able to confirm that the scanner worked so it can count as an entry. Similarly, if it's declined, it shouldn't be counted as an entry.

## Development

PoolTrack is a Kotlin app built with Jetpack Compose and an MVVM architecture (`model/` for data and repositories, `ui/` for screens and ViewModels, `swim/` for the notification service and background workers).

To build it yourself, create a Firebase project, register the Android app `com.github.se.pooltrack`, and save its `google-services.json` as `app/google-services.json`. The file is git-ignored.

```bash
./gradlew assembleDebug     # build
./gradlew check             # unit tests, lint, coverage gate
./gradlew ktfmtCheck        # formatting
./gradlew connectedDebugAndroidTest  # instrumented tests, with an emulator running
```

Install the pre-commit hook once per clone; it runs `ktfmtCheck` and aborts a badly formatted commit:

```bash
./.scripts/install-hooks
```

Contributions follow the rules in [AGENTS.md](AGENTS.md).
