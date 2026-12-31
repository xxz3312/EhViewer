#!/usr/bin/env bash
set -euo pipefail

# setup-android supplies the command-line tools even on images without an SDK.
sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$sdk_root" ]]; then
  echo "Android SDK root not set" >&2
  exit 1
fi
# Set both variables consistently for Gradle and the later APK checks.
if [[ -n "${GITHUB_ENV:-}" ]]; then
  printf 'ANDROID_HOME=%s\nANDROID_SDK_ROOT=%s\n' "$sdk_root" "$sdk_root" >> "$GITHUB_ENV"
fi
export ANDROID_HOME="$sdk_root" ANDROID_SDK_ROOT="$sdk_root"
command -v sdkmanager
sdkmanager --version

# SDK package IDs can use either the integer or major.minor naming scheme.
sdkmanager --sdk_root="$sdk_root" "platform-tools" "build-tools;37.0.0"
if [[ ! -f "$sdk_root/platforms/android-37/android.jar" && ! -f "$sdk_root/platforms/android-37.0/android.jar" ]]; then
  sdkmanager --sdk_root="$sdk_root" "platforms;android-37" || true
fi
if [[ ! -f "$sdk_root/platforms/android-37/android.jar" && ! -f "$sdk_root/platforms/android-37.0/android.jar" ]]; then
  sdkmanager --sdk_root="$sdk_root" "platforms;android-37.0"
fi
test -f "$sdk_root/platforms/android-37/android.jar" || test -f "$sdk_root/platforms/android-37.0/android.jar"
test -x "$sdk_root/build-tools/37.0.0/zipalign"
