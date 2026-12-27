#!/bin/bash
set -e
export PATH=$JAVA_HOME/bin:$PATH
BT=$ANDROID_SDK/build-tools/34.0.0
JAR=$ANDROID_SDK/platforms/android-34/android.jar
ROOT=$(cd "$(dirname "$0")" && pwd)
P=$ROOT/app
cp $ROOT/index.html $P/assets/index.html
mkdir -p $P/build/classes $P/build/dex
cd $P
$BT/aapt2 compile --dir res -o build/res.zip
$BT/aapt2 link -o build/unsigned.apk -I $JAR --manifest AndroidManifest.xml -A assets build/res.zip --min-sdk-version 24 --target-sdk-version 34
javac -encoding UTF-8 -source 8 -target 8 -cp $JAR -d build/classes src/com/nafi/nafigpt/MainActivity.java
$BT/d8 --lib $JAR --min-api 24 --output build/dex build/classes/com/nafi/nafigpt/*.class
cd build && zip -q unsigned.apk -j dex/classes.dex && cd ..
$BT/zipalign -f 4 build/unsigned.apk build/aligned.apk
$BT/apksigner sign --ks $KEYSTORE --ks-pass pass:$KEYSTORE_PASS --key-pass pass:$KEYSTORE_PASS --out $ROOT/NAFI-GPT.apk build/aligned.apk
echo BUILD_OK
