#!/usr/bin/env bash
# Copyright (c) 2026 NevanStudio. All rights reserved.
# Project: NevTune+
set -euo pipefail

SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
if [ ! -d "$SDK_DIR" ]; then
  echo "::error::Android SDK directory not found at $SDK_DIR"
  exit 1
fi

# GitHub-hosted Ubuntu runners preinstall the Android SDK under root ownership;
# ensure the runner user can accept licenses and install missing packages.
if command -v sudo >/dev/null 2>&1; then
  sudo chown -R "$(id -u):$(id -g)" "$SDK_DIR"
fi

SDKMANAGER="$SDK_DIR/cmdline-tools/latest/bin/sdkmanager"
if [ ! -x "$SDKMANAGER" ]; then
  SDKMANAGER="$(find "$SDK_DIR/cmdline-tools" -maxdepth 3 -type f -name sdkmanager 2>/dev/null | head -n 1 || true)"
fi
if [ -z "$SDKMANAGER" ]; then
  SDKMANAGER="$(command -v sdkmanager)"
fi

# Disable pipefail briefly so `yes` exiting on SIGPIPE does not fail the step.
set +o pipefail
yes | "$SDKMANAGER" --sdk_root="$SDK_DIR" --licenses >/dev/null
set -o pipefail

"$SDKMANAGER" --sdk_root="$SDK_DIR" --install \
  "ndk;28.2.13676358" \
  "cmake;3.22.1" \
  "platforms;android-37.0"
