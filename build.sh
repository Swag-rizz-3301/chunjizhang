#!/bin/bash
set -e
export LANG=C.UTF-8 LC_ALL=C.UTF-8
export JAVA_HOME=${ANDROID_TOOLS:-$HOME/workspace/tools}/jdk17
export PATH=$JAVA_HOME/bin:$PATH
SDK=${ANDROID_TOOLS:-$HOME/workspace/tools}/android-sdk
BT=$SDK/build-tools/34.0.0
JAR=$SDK/platforms/android-34/android.jar
cd "$(dirname "$0")"
rm -rf build && mkdir -p build/classes build/dex
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/base.apk -I $JAR --manifest AndroidManifest.xml --java build/gen build/res.zip --min-sdk-version 26 --target-sdk-version 34 --version-code 362 --version-name 17.106
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath $JAR -cp $JAR -d build/classes $(find src build/gen -name "*.java") 2>/dev/null || javac -encoding UTF-8 -source 8 -target 8 -cp $JAR -d build/classes $(find src build/gen -name "*.java")
$BT/d8 --lib $JAR --min-api 26 --output build/dex $(find build/classes -name "*.class")
cp build/dex/classes.dex build/classes.dex
cd build && zip -q base.apk classes.dex && cd ..
$BT/zipalign -f 4 build/base.apk build/aligned.apk
if [ ! -f jizhang.keystore ]; then
  keytool -genkeypair -keystore jizhang.keystore -alias jizhang -keyalg RSA -keysize 2048 -validity 10000 -storepass ${KEYSTORE_PASSWORD:?set KEYSTORE_PASSWORD} -keypass ${KEYSTORE_PASSWORD:?set KEYSTORE_PASSWORD} -dname "CN=Justin, O=Personal, C=CN"
fi
$BT/apksigner sign --ks jizhang.keystore --ks-pass pass:${KEYSTORE_PASSWORD:?set KEYSTORE_PASSWORD} --key-pass pass:${KEYSTORE_PASSWORD:?set KEYSTORE_PASSWORD} --out "chunjizhang.apk" build/aligned.apk
$BT/apksigner verify --verbose "chunjizhang.apk"
$BT/aapt2 dump badging "chunjizhang.apk" | head -5
ls -lh "chunjizhang.apk"
