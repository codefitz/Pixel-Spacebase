#!/usr/bin/env bash
# Keep sideloaded updates compatible with the selected published APK.
set -euo pipefail
cd "$(dirname "$0")/.."

sdk=${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$(sed -n 's/^sdk.dir=//p' local.properties 2>/dev/null || true)}}
if [[ -n "$sdk" ]]; then
    for dir in "$sdk"/build-tools/*; do
        if [[ -x "$dir/apksigner" && -x "$dir/aapt" ]]; then
            PATH="$dir:$PATH"
        fi
    done
fi
case ${1:-1.0.7} in
    1.0.7) expected=6ff57a71c83859c33ba0c8685cf10ea80523b4f3227864d2bd149296a7b81095
           suffix="" ;;
    1.0.6) expected=f34fc667b872d5fbfbfeaa4d188f7b177fa478800ebcf5f71562058d4cced9ff
           suffix="-for-1.0.6" ;;
    *) echo "Usage: $0 [1.0.7|1.0.6]" >&2; exit 2 ;;
esac
keystore=${PIXEL_ALPHA_KEYSTORE:-"$HOME/.android/debug.keystore"}
if [[ ! -f "$keystore" ]]; then
    echo "Restore the original signing keystore before building." >&2
    exit 1
fi

./gradlew :core:assembleRelease
out=core/build/outputs/apk/release
tmp=$(mktemp -d "$out/alpha.XXXXXX")
trap 'rm -f "$tmp/app.apk" "$tmp/app.apk.idsig"; rmdir "$tmp"' EXIT
apksigner sign --ks "$keystore" --ks-key-alias androiddebugkey --ks-pass pass:android \
    --out "$tmp/app.apk" "$out/core-release-unsigned.apk"
certs=$(apksigner verify --print-certs "$tmp/app.apk")
if ! grep -Fxq "Signer #1 certificate SHA-256 digest: $expected" <<< "$certs"; then
    echo "Wrong signing key. Restore the v${1:-1.0.7} keystore." >&2
    exit 1
fi
metadata=$(aapt dump badging "$tmp/app.apk")
package=${metadata%%$'\n'*}
code=$(sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p" <<< "$package")
if [[ "$package" != "package: name='com.wafitz.pixelspacebase' "* || "$code" -lt 10010 ]]; then
    echo "Incompatible package or version code: $package" >&2
    exit 1
fi
mv "$tmp/app.apk" "$out/Pixel-Spacebase-alpha-$code$suffix.apk"
echo "Verified $out/Pixel-Spacebase-alpha-$code$suffix.apk"
