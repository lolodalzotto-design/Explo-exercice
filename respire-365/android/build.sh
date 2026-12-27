#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Android SDK requis}"
BUILD_TOOLS="${ANDROID_HOME}/build-tools/35.0.0"
ANDROID_JAR="${ANDROID_HOME}/platforms/android-35/android.jar"
OUT="$PWD/build"
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex"
"$BUILD_TOOLS/aapt2" compile --dir res -o "$OUT/res.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --java "$OUT/gen" -o "$OUT/resources.apk" "$OUT/res.zip"
mapfile -t SOURCES < <(find src "$OUT/gen" -name '*.java' -type f)
javac -encoding UTF-8 -source 8 -target 8 -cp "$ANDROID_JAR" -d "$OUT/classes" "${SOURCES[@]}"
jar cf "$OUT/classes.jar" -C "$OUT/classes" .
"$BUILD_TOOLS/d8" --min-api 26 --lib "$ANDROID_JAR" --output "$OUT/dex" "$OUT/classes.jar"
cp "$OUT/resources.apk" "$OUT/unsigned.apk"
zip -q -j "$OUT/unsigned.apk" "$OUT/dex"/classes*.dex
"$BUILD_TOOLS/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
# Build de démonstration : clé temporaire, hors du dépôt, jamais publiée.
keytool -genkeypair -keystore "$OUT/test-signing.jks" -storepass android -keypass android -alias respire-test -dname "CN=Respire 365 Test" -keyalg RSA -keysize 2048 -validity 3650 -storetype JKS -noprompt
"$BUILD_TOOLS/apksigner" sign --ks "$OUT/test-signing.jks" --ks-pass pass:android --key-pass pass:android --out "$OUT/Respire365.apk" "$OUT/aligned.apk"
"$BUILD_TOOLS/apksigner" verify --verbose --print-certs "$OUT/Respire365.apk"
"$BUILD_TOOLS/aapt2" dump badging "$OUT/Respire365.apk"
sha256sum "$OUT/Respire365.apk" | sed 's@  .*@  Respire365.apk@' > "$OUT/Respire365.apk.sha256"
