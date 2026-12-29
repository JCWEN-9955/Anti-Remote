<div align="center">

  <img src="fastlane/metadata/android/en-US/images/icon.png" width="116" alt="Anti-Remote Logo" />

  <h1>Anti-Remote</h1>

  <p>
    <a href="README.md">繁體中文</a> &nbsp;|&nbsp; <strong>English</strong>
  </p>

  <p>
    <strong>Unified Android TV Wi-Fi &amp; IR Universal Remote (Material 3 / AMOLED)</strong><br />
    Control both Android / Google TV devices over local Wi-Fi and traditional Infrared (IR) TVs from one clean, single-handed AMOLED app.
  </p>

  <p>
    <a href="https://github.com/JCWEN-9955/Anti-Remote/releases/latest">
      <img src="https://img.shields.io/github/v/release/JCWEN-9955/Anti-Remote?style=flat-square&amp;color=2563EB" alt="Latest Release" />
    </a>
    <a href="https://github.com/JCWEN-9955/Anti-Remote/releases">
      <img src="https://img.shields.io/github/downloads/JCWEN-9955/Anti-Remote/total?style=flat-square&amp;color=0D9488" alt="Downloads" />
    </a>
    <img src="https://img.shields.io/badge/Android-6.0%2B-3DDC84?style=flat-square&amp;logo=android&amp;logoColor=white" alt="Android 6.0+" />
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?style=flat-square&amp;logo=kotlin&amp;logoColor=white" alt="Kotlin & Jetpack Compose" />
    <a href="LICENCE">
      <img src="https://img.shields.io/github/license/JCWEN-9955/Anti-Remote?style=flat-square" alt="License GPL-3.0" />
    </a>
  </p>

  <p>
    <a href="https://github.com/JCWEN-9955/Anti-Remote/releases/latest">
      <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F_Download_Latest_APK-GitHub_Releases-111827?style=for-the-badge" height="36" alt="Download Latest APK" />
    </a>
  </p>

</div>

---

## Screenshots

> Captured at 2× HiDPI from the Anti-Remote interactive UI simulator (default `40dp` logo).

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/01_box_mode_dark.png" width="230" alt="TV Box Mode (AMOLED Dark)" /><br />
        <sub><strong>1. TV Box Mode (AMOLED Dark)</strong><br />Brand pills, centered D-Pad &amp; top-right Back</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/02_tv_ir_mode.png" width="230" alt="TV IR Mode" /><br />
        <sub><strong>2. TV IR Mode</strong><br />HDMI 1–4 inputs, Exit &amp; TV Volume</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/03_smart_tv_wifi.png" width="230" alt="Smart TV Wi-Fi Mode" /><br />
        <sub><strong>3. Smart TV Wi-Fi Mode</strong><br />Auto smart layout for Android / Google TV</sub>
      </td>
    </tr>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/04_search_dialog.png" width="230" alt="Voice & Text Search Dialog" /><br />
        <sub><strong>4. Voice &amp; Text Search Dialog</strong><br />Nuvio / YouTube / Spotify quick search &amp; Del</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/05_settings_theme.png" width="230" alt="Theme Color Picker" /><br />
        <sub><strong>5. Custom Theme Picker</strong><br />Customize bg, card, text &amp; accent colors</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/06_light_edit_mode.png" width="230" alt="Light Theme & Inline Shortcut Edit" /><br />
        <sub><strong>6. Light Theme &amp; Shortcut Edit</strong><br />Inline jiggle, drag-reorder &amp; delete</sub>
      </td>
    </tr>
  </table>
</div>

---

## Quick Start Guide (5 Steps)

### Step 1: Install the APK & Pair via 6-Digit PIN
1. Download and install the latest Anti-Remote APK from **[GitHub Releases](https://github.com/JCWEN-9955/Anti-Remote/releases/latest)** (Android 6.0+).
2. Open **Settings (gear icon) → Connection & Devices → IP, Macros & Advanced**.
3. Enter the LAN IP of your TV Box or Android / Google TV (same Wi-Fi network) and enter the **6-digit hex PIN** displayed on your TV (port `6467`).

> Upgrading from an earlier `com.wen.integrated.remote` test build to `v1.0.0` (`com.antiremote.app`) installs as a fresh app; pair once on port `6467`, then remove the old test build.

### Step 2: Phone-Local Voice & Quick Search
- Tapping **Voice** launches Android's local speech recognizer (`RecognizerIntent`) directly and routes your query to **YouTube / Spotify / Nuvio** search results or any focused IME text field.
- Tapping **Search** opens the quick-search dialog (screenshot 4) with **`Nuvio Search`**, **`YouTube`**, and **`Spotify`** buttons side by side, plus a right-aligned **`Delete ⌫`** (`KEYCODE_DEL`) button that keeps the dialog open.

### Step 3: Customize Brand Shortcuts & Login Links
- The scrollable shortcut bar ships with **27 presets** (including `Nuvio`, `YouTube`, `Spotify`, and `Cable TV`).
- Tap **`+`** to add presets or custom URIs. Tap **`✎`** to enter inline edit mode (screenshot 6) with jiggle, drag-to-reorder, and **`✕`** removal.
- **Long-press** any OTT app pill (non-`keycode://`) to open its official `https://` TV login page and local account notes.

### Step 4: Dual-Mode Switching, Wi-Fi / IR Toggle & Power
- Slide between **TV Box** and **TV** at the top (screenshots 1–2). When you select a Wi-Fi-capable Android / Google TV brand (e.g., Sony or TCL), the TV tab automatically switches to the full smart remote UI (screenshot 3).
- Tap the status badge (`⇄`) above the D-Pad to toggle **Wi-Fi / IR** control on the fly.
- The top-right power button is tagged **BOX / TV** for independent control; **long-press** it to open the power menu (Box only, TV only, or both).

### Step 5: Custom AMOLED Colors, Refresh Rate & Languages
- Open **Settings → Appearance** to switch between **Dark (AMOLED)** and **Light**, customize all 4 palette slots (screenshot 5), and choose your preferred refresh rate (`Default / 60 / 90 / 120 / 144 Hz`).
- Built-in localization for **繁體中文**, **简体中文**, **English**, and **System Default** updates shortcut labels and categories live.

---

## Key Features

- **Ergonomic Dual-Mode Layout**: Sliding mode switcher, dynamically centered circular D-Pad with a `48dp` Back button aligned to Power, and a bottom-anchored 3-column dock (`CH +/−` | `Home / Menu` | `TV Vol +/−`).
- **Fixed Android TV Remote v2 IME Handling**: Prevents `remote_ime_batch_edit` from clobbering `remote_ime_key_inject` counters (inspired by `tronikos/androidtvremote2` PR #51), fixing text injection inside apps like Nuvio.
- **Universal IR Control**: Includes Panasonic 48-bit Kaseikyo (with discrete HDMI 1–4 codes), multi-brand IR presets, and community IRDB downloads. Wi-Fi mode works on phones without an IR blaster.
- **Extended Controls Sheet**: Top-right 4-square menu houses media playback controls, numpad, color keys, HDMI direct codes, and an IR code tester.

---

## Build from Source

### Prerequisites
- JDK 17, Android SDK 36
- Minimum Android version: Android 6.0 (API 23)

```bash
git clone https://github.com/JCWEN-9955/Anti-Remote.git
cd Anti-Remote
./gradlew :app:assembleDebug
```

Run formatting & unit tests:

```bash
./gradlew spotlessApply
./gradlew :androidtv:testDebugUnitTest :app:testDebugUnitTest \
  --tests "com.monuk7735.nope.remote.PanasonicProtocolTest" \
  --tests "com.monuk7735.nope.remote.IntegratedRemotePrefsTest"
```

### Release Signing & Key Custody

1. Generate a release keystore **outside** the repository using `keytool` (PKCS12, RSA 4096-bit, validity >= 25 years):

```bash
keytool -genkeypair -v \
  -storetype PKCS12 \
  -keystore ../anti-remote-release.jks \
  -alias anti-remote \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

2. Copy the template and fill in your keystore path, alias, and passwords (use forward slashes `/` in `storeFile` on Windows):

```bash
cp keystore.properties.example keystore.properties
```

3. Build the signed release APK and verify its signature (without `keystore.properties`, release builds never silently fall back to the debug key):

```bash
./gradlew :app:assembleRelease
# Output: app/build/outputs/apk/release/app-release.apk
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

> [!WARNING]
> **Key Custody Warning**: Store your `.jks` keystore file and passwords securely with an **off-site backup**. If you lose your release key, you cannot ship in-place updates to existing users. `.jks`, `.keystore`, and `keystore.properties` are gitignored — **never commit them to Git or share them in chat**.

---

## Security & Privacy

- **Zero telemetry, ads, or cloud accounts**: Device IPs, shortcuts, and pairing certificates remain strictly on-device.
- **Backup disabled (`android:allowBackup="false"`)**: Protects pairing private keys and saved labels from cloud or ADB backups.
- **Per-install pairing keystore password**: `androidtv_keystore.p12` uses a unique 256-bit `SecureRandom` password stored in app-private storage (`0600`), with zero hardcoded passwords in source. See `SECURITY.md` for details on Android TV v2 LAN TLS (`trust-all`) and public IRDB decoding.
- **Hardened download service**: `RepoDownloadService` is `android:exported="false"` with HTTPS enforcement and canonical path-traversal (Zip / Tar Slip) protection.
- **Least privilege**: Unused `RECORD_AUDIO` permission removed; external login links require `https://`.

See [SECURITY.md](SECURITY.md) for details.

---

## License & Acknowledgments

- Licensed under **[GNU GPL-3.0](LICENCE)**.
- Forked and enhanced from **[monuk7735/nope-remote](https://github.com/monuk7735/nope-remote)** — thanks to the original author and contributors.
- Community IR databases: [probonopd/irdb](https://github.com/probonopd/irdb), [irext/database](https://github.com/irext/database), [ysard/mi_remote_database](https://github.com/ysard/mi_remote_database), [Lucaslhm/Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB), and [flipperdevices/IRDB](https://github.com/flipperdevices/IRDB).
- Android TV Remote v2 IME counter fix reference: [tronikos/androidtvremote2](https://github.com/tronikos/androidtvremote2).
