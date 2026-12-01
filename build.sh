#!/usr/bin/env bash
# Builds the MOA collector APK with the Android SDK that GitHub's ubuntu runner provides.
# javac -> d8 -> aapt2 -> zipalign -> apksigner (no Gradle, same toolchain as the MOA repo CI).
set -euo pipefail

BT="$ANDROID_HOME/build-tools/35.0.0"
AJ="$ANDROID_HOME/platforms/android-35/android.jar"
RUN="${GITHUB_RUN_NUMBER:-1}"
VERSION_CODE="$RUN"
VERSION_NAME="1.0.$RUN"

rm -rf build dist
mkdir -p build/classes build/dex build/res dist .signing

javac -encoding UTF-8 -source 17 -target 17 -cp "$AJ" -d build/classes $(find src -name '*.java')
"$BT/d8" --release --min-api 26 --lib "$AJ" --output build/dex $(find build/classes -name '*.class')
"$BT/aapt2" compile --dir res -o build/res/compiled.zip
"$BT/aapt2" link -o build/base.apk -I "$AJ" --manifest AndroidManifest.xml -R build/res/compiled.zip \
  --min-sdk-version 26 --target-sdk-version 34 --version-code "$VERSION_CODE" --version-name "$VERSION_NAME"
(cd build/dex && zip -q -X ../base.apk classes.dex)
"$BT/zipalign" -p -f 4 build/base.apk build/aligned.apk

# Signing key lives only in the Actions cache of this branch (never committed).
if [ ! -f .signing/collector.p12 ]; then
  keytool -genkeypair -keystore .signing/collector.p12 -storetype PKCS12 \
    -storepass moacollector -keypass moacollector -alias collector \
    -keyalg RSA -keysize 2048 -validity 10950 -dname "CN=MOA Collector, O=Claude tool"
fi
"$BT/apksigner" sign --ks .signing/collector.p12 --ks-pass pass:moacollector --key-pass pass:moacollector \
  --ks-key-alias collector --out dist/moa-collector.apk build/aligned.apk

{
  echo "version $VERSION_NAME ($VERSION_CODE)  commit ${GITHUB_SHA:-local}"
  "$BT/apksigner" verify --verbose --print-certs dist/moa-collector.apk
  "$BT/aapt2" dump badging dist/moa-collector.apk | grep -E "^(package|sdkVersion|targetSdkVersion|uses-permission|application-label|launchable-activity)"
  (cd dist && sha256sum moa-collector.apk)
} | tee dist/BUILD_INFO.txt
