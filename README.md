# CELL RADAR

**Multi-technology wireless discovery and cellular diagnostics for Android.**

[راهنمای فارسی](README_FA.md)

CELL RADAR is a local-first Android application written in Java. It is designed to work without Google Play services and to keep ordinary radio observations on the phone. The project is tuned for Android 10+ (API 29+) and includes Persian localization for its main discovery flow.

## Current capabilities

### Nearby wireless discovery

- **Bluetooth Low Energy (BLE):** time-limited foreground scan, RSSI, advertised device name, address when exposed, advertised service UUIDs and TX power when reported.
- **Classic Bluetooth:** foreground discovery results, subject to device visibility and Android permissions.
- **Previously paired Bluetooth devices:** shown separately and explicitly labelled as paired history, not proof of current proximity.
- **Wi-Fi access points:** SSID when exposed, BSSID when exposed, RSSI, frequency, approximate channel, band and security capabilities.
- **Local service discovery:** DNS-SD/mDNS discovery for common advertised HTTP, HTTPS, printer, casting, AirPlay, SMB and SSH services on the connected LAN; resolved local IP/port details are shown when Android permits.
- **NFC tag reader:** connects to a tag only while the reader screen is visible and the user holds a compatible tag close to the handset. It displays tag technologies and reads NDEF records when supported.
- **Hardware capability checks:** Bluetooth LE, Wi-Fi, NFC, UWB, Wi-Fi RTT and Wi-Fi Aware availability.
- **Nearby scan export:** explicit CSV/JSON sharing of the current in-memory nearby observations.

### Cellular diagnostics

- Android Telephony API observations for GSM, WCDMA, TD-SCDMA, legacy CDMA (where reported), LTE and NR/5G where the modem and OEM expose them.
- Serving/registered and non-registered cells, MCC/MNC where applicable, cell identifiers, area/network codes, physical IDs, channel numbers, signal level and technology-specific signal metrics.
- SIM/subscription inventory and per-subscription scanning where Android grants access.
- Best-effort `requestCellInfoUpdate()` with cached-result fallback and measurement-age reporting.
- Local Room storage, scan history, signal analytics, CSV/JSON export and configurable retention.
- Optional OpenCellID cell-coordinate lookup after explicit opt-in and a per-cell user action.

### Maps and regional compatibility

- The map hand-off opens estimated coordinates in OpenStreetMap in the browser or installed map app.
- Google Maps SDK and Google Play services are not required.
- Nearby Bluetooth, Wi-Fi and LAN discovery is local and does not depend on OpenCellID or an external server.
- OpenCellID lookup is optional. If the provider is unreachable or has incomplete regional coverage, local scanning and analysis remain available.

## Android and radio limitations you must understand

This app deliberately uses public Android APIs. It does not use monitor mode, packet injection, deauthentication, silent tracking or root-only radio controls.

- Android 10+ does not guarantee a fresh cellular radio scan on every `getAllCellInfo()` call. `requestCellInfoUpdate()` is best-effort, modem/OEM dependent and rate-limited. Always inspect the observation timestamp.
- A modem-reported neighboring cell is not necessarily a separate nearby physical tower. Cell IDs describe logical cells/sectors; a provider's coordinates are database estimates.
- Wi-Fi scan results require the appropriate location permission and enabled Location Services. Android throttles scan requests. When a new scan is throttled, the app may show cached results and labels them as cached.
- Bluetooth devices may use randomized addresses, omit their names, or not advertise. A device that is not discoverable cannot be guaranteed to appear. A paired device is shown as previously paired, not as confirmed nearby.
- mDNS/DNS-SD discovers only services actively advertised on the same local network. It is not a universal inventory of every IP device.
- NFC is a tap-range technology (typically a few centimetres); it is not a room-scale scanner.
- UWB and Wi-Fi RTT are ranging technologies, not passive discovery methods. Accurate ranging requires compatible hardware at both ends (and, for UWB, a suitable peer/session exchange). CELL RADAR currently reports hardware availability but does not claim arbitrary UWB ranging.
- Android and individual phone models may withhold identifiers or signal fields even when permissions have been granted.
- Legacy CDMA is parsed only where a modem still reports it; Android deprecated its CDMA identity APIs in API 36. CDMA records do not have MCC/MNC, so the OpenCellID GSM/UMTS/LTE/NR lookup flow is not used for them.

## Requirements

- Android Studio with Android SDK Platform 36.
- JDK 17 or newer (JDK 21 is suitable).
- Gradle 8.13 through the included wrapper.
- Physical Android handset for meaningful radio testing. Emulator results do not represent a real modem or nearby radio environment.

## Configure OpenCellID (optional)

1. Copy `secrets.properties.example` to `secrets.properties` in the project root.
2. Add your own `OPENCELLID_API_KEY`.
3. Keep `secrets.properties` out of Git (it is ignored already).

An API key embedded in an APK can be extracted. For a public production release, put provider credentials behind a backend proxy with access controls and rate limits. CELL RADAR builds and its local scanning features work without this key.

## Build and verification

On Windows:

```bat
gradlew.bat assembleDebug
gradlew.bat testDebugUnitTest
gradlew.bat lint
```

On macOS/Linux:

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew lint
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`.

A GitHub Actions workflow runs the debug build, JVM unit tests and Android lint when the project is pushed to GitHub. Radio behavior still requires manual validation on real devices, Android versions and SIM/operator combinations.

## Permissions and privacy

- Fine location is requested at scan time for Wi-Fi scan results and cellular cell data, as required by Android.
- Bluetooth scan/connect and Android 13+ nearby-Wi-Fi permissions are requested only when nearby discovery is started.
- NFC reader mode is active only while the NFC reader screen is visible.
- Wireless discovery results are held in memory during the screen session; they are not uploaded or persisted. CSV/JSON export happens only after the user taps an export button and chooses a share target.
- Cellular observations and provider lookup cache are stored locally. External cell lookup is opt-in and initiated per cell.
- The app does not request SMS, call-log, contacts, camera or microphone permissions.
- Scan sessions are foreground and time-limited. No hidden or continuous discovery service is started.

## Research references

The implementation was reviewed against the design patterns and documented constraints of these projects and Android APIs:

- [WiFiAnalyzer](https://github.com/VREMSoftwareDevelopment/WiFiAnalyzer) — Wi-Fi AP/channel analysis, signal history, filtering and local-first privacy.
- [NetInspector](https://github.com/EnthusiastDeveloper/NetInspector) — LAN service discovery and local network diagnostics.
- [NetView](https://github.com/ankitnitk/NetView) and [Atalaya](https://github.com/aeri/Atalaya) — cellular observation, multi-SIM and modem/OEM limitations.
- [Android BLE scanning guide](https://developer.android.com/develop/connectivity/bluetooth/ble/find-ble-devices), [Wi-Fi scan guide](https://developer.android.com/develop/connectivity/wifi/wifi-scan), [NFC overview](https://developer.android.com/develop/connectivity/nfc) and [UWB guide](https://developer.android.com/develop/connectivity/uwb).

No third-party project's source code is copied into CELL RADAR. Review each project's license before reusing its code or assets.

## Additional feature matrix

See [FEATURE_MATRIX_FA.md](FEATURE_MATRIX_FA.md) for a feature-by-feature implementation and limitation matrix.

## Attribution

**Created and maintained by Iliya Yousfvand** — `ilianothing`  
GitHub: <https://github.com/v0idnetwork>  
Email: <mailto:ilianothingg@gmail.com>

OpenCellID data is © OpenCellID contributors and subject to [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). See [OpenCellID](https://opencellid.org/).
