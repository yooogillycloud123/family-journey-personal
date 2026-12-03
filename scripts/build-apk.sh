#!/usr/bin/env bash
set -euo pipefail
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
BT="$SDK/build-tools/35.0.0"
ANDROID="$SDK/platforms/android-35/android.jar"
OUT="$PWD/build/sdk-apk"
mkdir -p "$OUT/classes" "$OUT/dex"
test -f "$ANDROID"
python3 - "$OUT/AndroidManifest.xml" <<'PY'
import sys, xml.etree.ElementTree as ET
ns='http://schemas.android.com/apk/res/android'
ET.register_namespace('android',ns)
tree=ET.parse('app/src/main/AndroidManifest.xml')
root=tree.getroot()
root.set('package','com.moa.video')
root.set('{'+ns+'}versionCode','4')
root.set('{'+ns+'}versionName','0.4.0')
tree.write(sys.argv[1],encoding='utf-8',xml_declaration=True)
PY
javac -source 8 -target 8 -bootclasspath "$ANDROID" -d "$OUT/classes" $(find app/src/main/java -name '*.java' -print)
jar cf "$OUT/classes.jar" -C "$OUT/classes" .
"$BT/d8" --lib "$ANDROID" --min-api 26 --output "$OUT/dex" "$OUT/classes.jar"
"$BT/aapt2" link -I "$ANDROID" --manifest "$OUT/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 35 -o "$OUT/base.apk"
python3 - "$OUT" <<'PY'
import sys, zipfile, pathlib
p=pathlib.Path(sys.argv[1])
with zipfile.ZipFile(p/'base.apk','a') as z:
 for f in sorted((p/'dex').glob('classes*.dex')):
  z.write(f,f.name,compress_type=zipfile.ZIP_STORED)
 for f in pathlib.Path('app/src/main/assets').rglob('*'):
  if f.is_file(): z.write(f,'assets/'+f.relative_to('app/src/main/assets').as_posix(),compress_type=zipfile.ZIP_DEFLATED)
PY
"$BT/zipalign" -f -p 4 "$OUT/base.apk" "$OUT/aligned.apk"
if [ -n "${MOA_VIDEO_KEYSTORE_B64:-}" ]; then
 : "${MOA_VIDEO_KEYSTORE_PASSWORD:?missing keystore password}"
 : "${MOA_VIDEO_KEY_ALIAS:?missing key alias}"
 : "${MOA_VIDEO_KEY_PASSWORD:?missing key password}"
 printf '%s' "$MOA_VIDEO_KEYSTORE_B64" | base64 -d > "$OUT/signing.jks"
 chmod 600 "$OUT/signing.jks"
 trap 'rm -f "$OUT/signing.jks"' EXIT
 "$BT/apksigner" sign --ks "$OUT/signing.jks" --ks-key-alias "$MOA_VIDEO_KEY_ALIAS" --ks-pass env:MOA_VIDEO_KEYSTORE_PASSWORD --key-pass env:MOA_VIDEO_KEY_PASSWORD --out "$OUT/MOA-Video-MAX-R004.apk" "$OUT/aligned.apk"
else
 keytool -genkeypair -noprompt -keystore "$OUT/test.jks" -storepass android -keypass android -alias androiddebugkey -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -keysize 2048 -validity 10000
 "$BT/apksigner" sign --ks "$OUT/test.jks" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "$OUT/MOA-Video-MAX-R004.apk" "$OUT/aligned.apk"
 rm -f "$OUT/test.jks"
fi
"$BT/apksigner" verify --verbose --print-certs "$OUT/MOA-Video-MAX-R004.apk"
"$BT/aapt" dump badging "$OUT/MOA-Video-MAX-R004.apk" | head -n 10
sha256sum "$OUT/MOA-Video-MAX-R004.apk"
