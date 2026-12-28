#!/usr/bin/env bash
# Keep sideloaded updates compatible with v1.0.6 and v1.0.7 alpha r2.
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
if [[ $# -ne 0 ]]; then
    echo "Usage: $0 (one signing key now covers v1.0.6 and v1.0.7 alpha r2)" >&2
    exit 2
fi
if [[ ! -f "${PIXEL_ALPHA_KEYSTORE:-$HOME/.android/pixel-spacebase.keystore}" ]]; then
    echo "Restore the Studio key at ~/.android/pixel-spacebase.keystore or set PIXEL_ALPHA_KEYSTORE." >&2
    exit 1
fi

./gradlew :core:assembleRelease
out=core/build/outputs/apk/release
apk="$out/core-release.apk"
apksigner verify --print-certs "$apk"
metadata=$(aapt dump badging "$apk")
package=${metadata%%$'\n'*}
code=$(sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p" <<< "$package")
if [[ "$package" != "package: name='com.wafitz.pixelspacebase' "* || "$code" -lt 10010 ]]; then
    echo "Incompatible package or version code: $package" >&2
    exit 1
fi
cp "$apk" "$out/Pixel-Spacebase-alpha-$code.apk"
echo "Verified $out/Pixel-Spacebase-alpha-$code.apk"
