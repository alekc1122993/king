#!/usr/bin/env bash
# Копирует инструменты сборки из установленного Android SDK.
# Нужны: JDK (javac, keytool) и сам SDK (platform + build-tools).
set -e
cd "$(dirname "$0")/.."

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
[ -d "$SDK" ] || { echo "Нет Android SDK: укажи ANDROID_HOME" >&2; exit 1; }

PLATFORM="$(ls -d "$SDK"/platforms/android-* 2>/dev/null | sort -V | tail -1)"
BT="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1)"
[ -n "$PLATFORM" ] || { echo "Нет platforms/android-*" >&2; exit 1; }
[ -n "$BT" ] || { echo "Нет build-tools/*" >&2; exit 1; }

echo "platform: $(basename "$PLATFORM")"
echo "build-tools: $(basename "$BT")"

cp "$PLATFORM/android.jar" tools/android.jar
cp "$BT/lib/r8.jar" tools/r8.jar
if [ -f "$BT/lib/apksigner.jar" ]; then
    cp "$BT/lib/apksigner.jar" tools/apksig.jar
elif [ -f "$BT/lib/apksig.jar" ]; then
    cp "$BT/lib/apksig.jar" tools/apksig.jar
else
    echo "Не нашёл apksig.jar в build-tools" >&2
    exit 1
fi

if [ ! -f tools/debug.keystore ]; then
    keytool -genkeypair -keystore tools/debug.keystore \
        -storepass android -keypass android -alias androiddebugkey \
        -dname "CN=Android Debug,O=Android,C=US" \
        -keyalg RSA -keysize 2048 -validity 10000
fi

echo "готово: tools/android.jar, tools/r8.jar, tools/apksig.jar, tools/debug.keystore"
