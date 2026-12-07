#!/usr/bin/env bash
set -euo pipefail
app=ro.atf.speech.android
activity=$app/.SpeechActivity
apk="$RUNNER_TEMP/SpeechLab-0.1.0.apk"
evidence="$RUNNER_TEMP/speech-android-evidence"
mkdir -p "$evidence"
sha256sum "$apk" > "$evidence/apk.sha256"
adb shell getprop ro.build.version.sdk > "$evidence/android-api.txt"
adb shell dumpsys webviewupdate > "$evidence/webview.txt"
trap 'adb logcat -d > "$evidence/logcat.txt"' EXIT
adb shell svc wifi enable
adb shell svc data enable
adb shell settings put global private_dns_mode off
for _ in $(seq 1 24); do
    adb shell dumpsys connectivity > "$evidence/connectivity.txt"
    if grep -q 'Default network:' "$evidence/connectivity.txt" && grep -q 'VALIDATED' "$evidence/connectivity.txt"; then
        break
    fi
    sleep 5
done
adb install "$apk" | tee "$evidence/install.txt"
grep -q Success "$evidence/install.txt"
adb shell am start -W -n "$activity" | tee "$evidence/launch.txt"
grep -q 'Status: ok' "$evidence/launch.txt"
for _ in $(seq 1 36); do
    adb shell uiautomator dump /sdcard/speech-lab.xml >/dev/null || true
    adb pull /sdcard/speech-lab.xml "$evidence/screen.xml" >/dev/null || true
    if grep -q 'Start microphone' "$evidence/screen.xml" 2>/dev/null; then
        adb exec-out screencap -p > "$evidence/screen.png"
        grep -q 'Change address' "$evidence/screen.xml"
        printf '%s\n' 'Install PASS' 'Activity PASS' 'Hosted EN controls PASS' > "$evidence/verdict.txt"
        exit 0
    fi
    if grep -q 'Speech Lab is unavailable' "$evidence/screen.xml" 2>/dev/null; then
        adb shell input tap 160 128
    fi
    sleep 5
done
adb exec-out screencap -p > "$evidence/screen.png"
exit 1
