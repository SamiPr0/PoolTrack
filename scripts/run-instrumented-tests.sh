#!/usr/bin/env bash
# Runs the instrumented tests on the emulator that the CI job has just started.
#
# `sys.boot_completed` can be set before the system is ready to launch an activity, and a test
# that starts in that window fails with "No compose hierarchies found in the app" (issue #213).
# So wait for the package manager, wake and unlock the screen, then run the tests. A failure is
# retried once; the first run's "<test> FAILED" lines stay in the log, so a flake stays visible.
set -u

adb wait-for-device
until [ "$(adb shell getprop sys.boot_completed | tr -d '\r')" = "1" ]; do sleep 2; done
until adb shell pm path android >/dev/null 2>&1; do sleep 2; done
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard
adb shell input keyevent 82
adb shell settings put global window_animation_scale 0
adb shell settings put global transition_animation_scale 0
adb shell settings put global animator_duration_scale 0

if ./gradlew connectedCheck --parallel --build-cache; then
  exit 0
fi

echo "::warning::The instrumented tests failed (see the FAILED lines above); retrying once."
exec ./gradlew connectedCheck --parallel --build-cache
