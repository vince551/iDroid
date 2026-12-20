#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-or-later
# Build and validate the standalone, ABI-neutral iDroid Lite APK.
set -eu
cd "$(dirname "$0")/.."
SDK="${ANDROID_HOME:-$HOME/dev/env/android-sdk}"
BT_VERSION="$(ls "$SDK/build-tools" | sort -V | tail -1)"
PLATFORM="$(ls "$SDK/platforms" | sort -V | tail -1)"
BT="$SDK/build-tools/$BT_VERSION"
JAR="$SDK/platforms/$PLATFORM/android.jar"
for tool in aapt2 d8 zipalign apksigner; do
  [ -x "$BT/$tool" ] || { echo "Missing Android build tool: $BT/$tool" >&2; exit 1; }
done
[ -f "$JAR" ] || { echo "Android SDK platform not found: $JAR" >&2; exit 1; }
O=build/lite-apk
rm -rf "$O"
mkdir -p "$O/classes" "$O/gen" "$O/dex"
"$BT/aapt2" compile --dir lite-app/res -o "$O/res.zip"
"$BT/aapt2" link -o "$O/base.apk" -I "$JAR" --manifest lite-app/AndroidManifest.xml --java "$O/gen" "$O/res.zip"
find lite-app/src "$O/gen" -name '*.java' -print > "$O/java-sources.txt"
javac --release 8 -Xlint:-options -cp "$JAR" -d "$O/classes" @"$O/java-sources.txt"
find "$O/classes" -name '*.class' -print > "$O/dex-args.txt"
"$BT/d8" --lib "$JAR" --min-api 23 --output "$O/dex" @"$O/dex-args.txt"
(cd "$O/dex" && zip -q -j ../base.apk classes.dex)
"$BT/zipalign" -f 4 "$O/base.apk" "$O/aligned.apk"
mkdir -p build
KS=build/lite-debug.keystore
[ -f "$KS" ] || keytool -genkeypair -keystore "$KS" -storepass android -keypass android -alias lite -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=iDroid Lite" >/dev/null 2>&1
"$BT/apksigner" sign --ks "$KS" --ks-pass pass:android --key-pass pass:android --out "$O/iDroid-Lite.apk" "$O/aligned.apk"
"$BT/zipalign" -c 4 "$O/iDroid-Lite.apk"
"$BT/apksigner" verify --verbose "$O/iDroid-Lite.apk"
unzip -t "$O/iDroid-Lite.apk" >/dev/null
BADGING="$("$BT/aapt2" dump badging "$O/iDroid-Lite.apk")"
printf '%s\\n' "$BADGING" | grep -q "package: name='dev.idroid.lite'"
printf '%s\\n' "$BADGING" | grep -q "sdkVersion:'23'"
unzip -Z1 "$O/iDroid-Lite.apk" | grep -qx 'classes.dex'
if unzip -Z1 "$O/iDroid-Lite.apk" | grep -q '^lib/'; then
  echo "Lite APK must not bundle native libraries" >&2
  exit 1
fi
printf '%s\\n' "$BADGING" | head -5
ls -lh "$O/iDroid-Lite.apk"
