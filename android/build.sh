#!/bin/bash
set -eu
cd "$(dirname "$0")"
B=sdk/android-15
J=sdk/android-35/android.jar
mkdir -p out/classes out/dex
"$B/aapt2" compile --dir res -o out/res.zip
"$B/aapt2" link -I "$J" --manifest AndroidManifest.xml --min-sdk-version 26 --target-sdk-version 35 -A assets -o out/base.apk out/res.zip
java -jar sdk/ecj.jar -1.8 -encoding UTF-8 -proc:none -bootclasspath "$J:$B/core-lambda-stubs.jar" -d out/classes src/*.java
"$B/d8" --release --min-api 26 --lib "$J" --output out/dex out/classes/com/workit/tracker/mobile/*.class
(cd out/dex && zip -q -0 ../base.apk classes.dex)
"$B/zipalign" -f -p 4 out/base.apk out/aligned.apk
"$B/apksigner" sign --ks signing/workit.p12 --ks-pass file:signing/pass --ks-key-alias workit --out out/Work-It.apk out/aligned.apk
"$B/apksigner" verify --verbose --print-certs out/Work-It.apk
"$B/zipalign" -c 4 out/Work-It.apk
"$B/aapt" dump badging out/Work-It.apk | head -18
