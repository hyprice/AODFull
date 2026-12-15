#!/bin/sh
# Ubuntu 24.04: sudo apt install openjdk-21-jdk-headless aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 zip
set -e
J=/usr/lib/android-sdk/platforms/android-23/android.jar
rm -rf build && mkdir -p build/stubs build/cls
javac --release 8 -cp $J -d build/stubs $(find stubs -name '*.java')
javac --release 8 -cp $J:build/stubs -d build/cls src/com/hyprice/aodfull/Main.java
dalvik-exchange --dex --min-sdk-version=26 --output=build/classes.dex build/cls
aapt package -f -M AndroidManifest.xml -A assets -I $J -F build/u.apk
(cd build && zip -q u.apk classes.dex)
zipalign -f 4 build/u.apk build/a.apk
[ -f key.jks ] || keytool -genkeypair -keystore key.jks -storepass android -keypass android -alias a -keyalg RSA -keysize 2048 -validity 10000 -dname CN=Hyprice
apksigner sign --ks key.jks --ks-pass pass:android --out AODFull.apk build/a.apk
echo "Selesai: AODFull.apk"
