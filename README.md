# AODFull

Modul Xposed untuk AOD Tecno (`com.transsion.aod`): gaya Photo Frame diubah menjadi foto full screen dengan jam bertumpuk bergaya kaca.

Author: **Hyprice** · Versi 1.1

## Kebutuhan
- Tecno Camon 50 Ultra, HiOS 16 (dibuat dari AlwaysOnDisplay 16.03.00.057)
- Root (KernelSU-Next), Zygisk Next, dan Vector/LSPosed

## Pasang
1. Install APK, aktifkan di Vector, scope: **AlwaysOnDisplay**.
2. Salin foto (sebagai root):
   ```
   F=/data/data/com.transsion.aod/files
   mkdir -p $F
   cp /sdcard/Download/foto.jpg $F/aodfull.jpg
   chown system:system $F $F/aodfull.jpg
   ```
3. Reboot, pilih gaya AOD **Photo Frame**, lalu kunci layar.

## Build
`sh build.sh` (paket yang dibutuhkan tertulis di dalam skrip).
APK hasil build sendiri punya tanda tangan berbeda: uninstall versi lama dulu.
