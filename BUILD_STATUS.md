# CELL RADAR build and verification status

## Work completed in this revision

- Added foreground Bluetooth LE scanning with RSSI, advertised name, exposed address, service UUIDs and reported TX power.
- Added Classic Bluetooth discovery and a separate label for previously paired devices.
- Added Wi-Fi access-point observations: SSID/BSSID when exposed, RSSI, frequency, band, channel and advertised security capabilities.
- Added DNS-SD/mDNS discovery of common local services on the connected LAN.
- Added a foreground NFC tag reader for tag IDs, technology lists and cached NDEF records.
- Extended cellular parsing to TD-SCDMA and best-effort legacy CDMA records where the Android modem still reports them.
- Added hardware capability reporting for Bluetooth LE, Wi-Fi, NFC, UWB, Wi-Fi RTT and Wi-Fi Aware.
- Added runtime permission requests, bounded scanning, scan cleanup on lifecycle transitions, cached Wi-Fi result labelling, and a nearby-device tab.
- Fixed the `text("Ready")` call site by adding the one-argument `BaseRadarFragment.text()` overload.
- Removed the Google Maps SDK dependency and moved cell-coordinate map viewing to OpenStreetMap via an external map/browser intent.
- Added creator attribution, MIT license, English and Persian READMEs, nearby CSV/JSON sharing, model and identifier-validator tests, and a GitHub Actions build/test/lint workflow.

## Checks completed in this environment

- Parsed all 15 Android XML resource/manifest files successfully.
- Checked that Java `R.string` references are represented in the resource files (the only regex match not present is an `android.R.string` platform resource).
- Checked that English and Persian resource key sets match.
- Ran `javac -proc:none` over the Java source set. Java parsing produced no syntax diagnostics, but compilation could not be completed because Android, AndroidX, Material and third-party dependency classes are not installed in this environment.

## Not verified here

- Gradle project sync or Android compilation.
- Unit-test execution.
- Android lint.
- APK generation or installation.
- Bluetooth Classic/BLE behavior on physical handsets.
- TD-SCDMA / legacy CDMA parsing and regional OpenCellID behavior on supported modem hardware.
- Wi-Fi scan freshness and throttling behavior on physical handsets.
- mDNS service discovery across router brands and access-point isolation settings.
- NFC tag reading on physical NFC hardware.
- Telephony behavior with Iranian operator SIMs, different phone OEMs and 4G/5G network modes.
- OpenCellID connectivity and coverage from Iranian networks.

The included Gradle wrapper attempted to download Gradle 8.13 from `services.gradle.org`, but this environment could not resolve the host (`UnknownHostException`). No Android SDK / `android.jar` is installed in the environment. Therefore this revision is **not represented as a successful APK build**.

## Required verification on a development machine

Open the project in Android Studio with JDK 17+, Android SDK Platform 36 and working Maven/Gradle access, then run:

```bat
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
gradlew.bat lint
```

Then test on at least one Android 10/11 device and one Android 12+ device. Verify Bluetooth permissions, Wi-Fi Location Services requirements, scan throttling, NFC support, SIM enumeration, LTE/NR cell identifiers and real modem timestamps. A physical-device test report is required before calling the application production-ready.
