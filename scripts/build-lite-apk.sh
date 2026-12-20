#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-or-later
# Builds the independent, ABI-neutral iDroid Lite companion APK.
set -eu
cd "$(dirname "$0")/.."
SDK="${ANDROID_HOME:-$HOME/dev/env/android-sdk}"
BT="$SDK/build-tools/$(ls "$SDK/build-tools" | sort -V | tail -1)"
PLATFORM="$(ls "$SDK/platforms" | sort -V | tail -1)"
JAR="$SDK/platforms/$PLATFORM/android.jar"
[ -f "$JAR" ] || { echo "Android SDK platform not found" >&2; exit 1; }
O=build/lite-apk
rm -rf "$O"
mkdir -p "$O/classes" "$O/gen" "$O/dex"
"$BT/aapt2" compile --dir lite-app/res -o "$O/res.zip"
"$BT/aapt2" link -o "$O/base.apk" -I "$JAR" --manifest lite-app/AndroidManifest.xml --java "$O/gen" "$O/res.zip"
javac --release 8 -Xlint:-options -cp "$JAR" -d "$O/classes" $(find lite-app/src "$O/gen" -name '*.java')
find "$O/classes" -name '*.class' > "$O/dex-args.txt"
"$(ls "$BT"/d8 "$BT"/d8.bat 2>/dev/null | head -1)" --lib "$JAR" --min-api 23 --output "$O/dex" @"$O/dex-args.txt"
(cd "$O/dex" && zip -q -j ../base.apk classes.dex)
"$BT/zipalign" -f 4 "$O/base.apk" "$O/aligned.apk"
mkdir -p build
KS=build/lite-debug.keystore
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias lite -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=iDroid Lite" >/dev/null 2>&1
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android --out "$O/iDroid-Lite.apk" "$O/aligned.apk"
"$BT/aapt2" dump badging "$O/iDroid-Lite.apk" | head -5
ls -lh "$O/iDroid-Lite.apk"
