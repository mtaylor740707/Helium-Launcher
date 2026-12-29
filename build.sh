#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")" && pwd)"
OUT="$ROOT/out"
ANDROID_JAR="${ANDROID_JAR:-$ROOT/android-stub.jar}"
FRAMEWORK_RES="${FRAMEWORK_RES:-/system/framework/framework-res.apk}"

for tool in aapt javac dx apksigner keytool zip; do
    command -v "$tool" >/dev/null 2>&1 || {
        echo "Missing required build tool: $tool" >&2
        exit 1
    }
done

if [[ ! -f "$ANDROID_JAR" ]]; then
    echo "Android API jar not found: $ANDROID_JAR (set ANDROID_JAR to its path)" >&2
    exit 1
fi

if [[ ! -f "$FRAMEWORK_RES" ]]; then
    echo "Android framework resources not found: $FRAMEWORK_RES (set FRAMEWORK_RES to its path)" >&2
    exit 1
fi

rm -rf "$OUT"
mkdir -p "$OUT/classes"

aapt package -f -M "$ROOT/AndroidManifest.xml" -I "$FRAMEWORK_RES" \
    -F "$OUT/base.apk"
javac --release 8 -cp "$ANDROID_JAR" -d "$OUT/classes" \
    "$ROOT/src/com/wkt21/helium/MainActivity.java"
dx --dex --output="$OUT/classes.dex" "$OUT/classes"

cp "$OUT/base.apk" "$OUT/helium-unsigned.apk"
(
    cd "$OUT"
    zip -q helium-unsigned.apk classes.dex
)

KEYSTORE="${KEYSTORE:-$ROOT/debug.keystore}"
if [[ ! -f "$KEYSTORE" ]]; then
    keytool -genkeypair -keystore "$KEYSTORE" -alias debugkey \
        -storepass android -keypass android -keyalg RSA -keysize 2048 \
        -validity 10000 -dname "CN=Helium,O=wkt21,C=US"
fi

apksigner sign --ks "$KEYSTORE" --ks-pass pass:android \
    --out "$ROOT/helium.apk" "$OUT/helium-unsigned.apk"
apksigner verify "$ROOT/helium.apk"
echo "Built and verified: $ROOT/helium.apk"
