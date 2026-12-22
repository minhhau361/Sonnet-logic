#!/usr/bin/env bash
# Cài Android SDK cho Codespace (chạy lại nhiều lần vẫn an toàn).
set -euo pipefail

SDK="${ANDROID_HOME:-$HOME/android-sdk}"
TOOLS="$SDK/cmdline-tools/latest"
ZIP_URL="https://dl.google.com/android/repository/commandlinetools-linux-11076708_latest.zip"

if [ ! -x "$TOOLS/bin/sdkmanager" ]; then
  tmp="$(mktemp -d)"
  curl -fsSL "$ZIP_URL" -o "$tmp/tools.zip"
  unzip -q "$tmp/tools.zip" -d "$tmp"
  mkdir -p "$SDK/cmdline-tools"
  rm -rf "$TOOLS"
  mv "$tmp/cmdline-tools" "$TOOLS"
  rm -rf "$tmp"
fi

yes | "$TOOLS/bin/sdkmanager" --licenses >/dev/null || true
"$TOOLS/bin/sdkmanager" "platform-tools" "platforms;android-35" "build-tools;35.0.0"

cd "$(dirname "$0")/.."
echo "sdk.dir=$SDK" > local.properties
chmod +x gradlew
echo "✅ Xong. Build APK bằng: ./gradlew assembleDebug"
