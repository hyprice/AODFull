##INDONESIAN VERSION

# AODFull

Modul Xposed untuk AOD Tecno (`com.transsion.aod`): gaya Photo Frame diubah menjadi foto full screen dengan jam bertumpuk bergaya kaca.

Author: **Hyprice** · Versi 1.1

## Kebutuhan
- HiOS 16 (dibuat dari AlwaysOnDisplay 16.03.00.057)
- Root (KernelSU-Next), Zygisk Next, dan Vector/LSPosed

## Pasang
1. Install APK, aktifkan di Vector, scope: **AlwaysOnDisplay**.
2. Salin foto yang di inginkan ke folder Download
3. Ganti nama filenya dengan "foto.jpg"
4. Paste command di bawah ke terminal seperti termux atau yang lain:
   ```
   su
   F=/data/data/com.transsion.aod/files
   mkdir -p $F
   cp /sdcard/Download/foto.jpg $F/aodfull.jpg
   chown system:system $F $F/aodfull.jpg
   ```
5. Reboot, pilih gaya AOD **Photo Frame**, lalu kunci layar.

## Build
`sh build.sh` (paket yang dibutuhkan tertulis di dalam skrip).
APK hasil build sendiri punya tanda tangan berbeda: uninstall versi lama dulu.


##ENGLISH VERSION:

AODFull

An Xposed module for Tecno AOD ("com.transsion.aod"): transforms the Photo Frame style into a full-screen photo display with a stacked, glass-style clock.

Author: Hyprice · Version 1.1

Requirements

- HiOS 16 (built using AlwaysOnDisplay 16.03.00.057)
- Root access (KernelSU-Next), Zygisk Next, and Vector/LSPosed

Installation

1. Install the APK and enable the module in Vector. Set the scope to AlwaysOnDisplay.

2. Copy your desired photo into the Download folder.

3. Rename the file to "foto.jpg".

4. Paste the following commands into a terminal emulator such as Termux:
   
   su
F=/data/data/com.transsion.aod/files
mkdir -p $F
cp /sdcard/Download/foto.jpg $F/aodfull.jpg
chown system:system $F $F/aodfull.jpg

5. Reboot your device, select the Photo Frame AOD style, and lock your screen.

Building

Run "sh build.sh" (required packages are listed in the script).

Self-built APKs have a different signing key. Uninstall the previous version before installing your own build.
