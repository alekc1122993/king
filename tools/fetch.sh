#!/usr/bin/env bash
# Копирует инструменты сборки из установленного Android SDK.
# Нужны: JDK (javac, keytool) и сам SDK (platform + build-tools).
set -e
cd "$(dirname "$0")/.."

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
[ -d "$SDK" ] || { echo "Нет Android SDK: укажи ANDROID_HOME" >&2; exit 1; }

# Платформа: android-33, если есть, иначе самая новая.
PLATFORM="$(ls -d "$SDK"/platforms/android-33 2>/dev/null | head -1)"
[ -n "$PLATFORM" ] || PLATFORM="$(ls -d "$SDK"/platforms/android-* 2>/dev/null | sort -V | tail -1)"
[ -n "$PLATFORM" ] || { echo "Нет platforms/android-*" >&2; exit 1; }

# build-tools: самая новая версия с apksigner.jar и компилятором D8.
# В новых build-tools нет lib/r8.jar, зато есть lib/d8.jar — класс D8 лежит там.
BT=""
for d in $(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -Vr); do
    if [ -f "$d/lib/apksigner.jar" ] && { [ -f "$d/lib/r8.jar" ] || [ -f "$d/lib/d8.jar" ]; }; then
        BT="$d"
        break
    fi
done
[ -n "$BT" ] || { echo "Нет build-tools с lib/d8.jar и lib/apksigner.jar" >&2; exit 1; }

echo "platform: $(basename "$PLATFORM")"
echo "build-tools: $(basename "$BT")"

cp "$PLATFORM/android.jar" tools/android.jar
if [ -f "$BT/lib/r8.jar" ]; then
    cp "$BT/lib/r8.jar" tools/r8.jar
else
    cp "$BT/lib/d8.jar" tools/r8.jar
fi
cp "$BT/lib/apksigner.jar" tools/apksig.jar

if [ ! -f tools/debug.keystore ]; then
    keytool -genkeypair -keystore tools/debug.keystore \
        -storepass android -keypass android -alias androiddebugkey \
        -dname "CN=Android Debug,O=Android,C=US" \
        -keyalg RSA -keysize 2048 -validity 10000
fi

echo "готово: tools/android.jar, tools/r8.jar, tools/apksig.jar, tools/debug.keystore"
