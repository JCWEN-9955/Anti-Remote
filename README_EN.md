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
3. Tap **Scan LAN Boxes (mDNS)** to auto-discover, or manually enter the LAN IP of your TV Box or Android / Google TV (same Wi-Fi network), then enter the **6-digit hex PIN** displayed on your TV (port `6467`).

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

## Complete Feature List

### 1. Dual-Mode Unified Remote & One-Handed Ergonomics
- **Sliding dual-mode switcher**: Smoothly toggle between **TV Box** and **TV** at the top with a link-pulse animation.
- **Automatic HDMI / input switching**: Switching to Box can automatically trigger a discrete **HDMI 1** IR code or an **`AV → Down → OK` macro** (configurable step count and delay in ms) plus Box wakeup; returning to TV supports **6 configurable actions** (Home, built-in YouTube, Digital TV, Apps, Exit, AV Input).
- **Automatic Smart TV layout**: Selecting a Wi-Fi-capable Android / Google TV brand switches the TV tab to the full smart remote UI with support for a separate TV Wi-Fi IP.
- **One-handed layout**: Dynamically centered circular D-Pad with a `48dp` Back button aligned to Power, a **single-cell dual-state Mute button** (switches icon between muted and unmuted), a bottom-anchored 3-column dock (`CH +/−` | `Home / Menu` | `TV Vol +/−`), and haptic feedback.
- **Phone hardware volume key routing**: Physical side volume keys control **TV IR volume** by default and can be switched to **Box Wi-Fi volume** in settings.

### 2. Wi-Fi (Android TV Remote v2) & IR Dual Transport
- **Android TV Remote v2**: Supports **mDNS LAN auto-discovery** and manual IP entry (ports `6466`/`6467`), 6-digit hex PIN pairing, and manual re-pairing.
- **Instant Wi-Fi / IR toggle**: Tap the status badge (`⇄`) above the D-Pad to switch transports on the fly; the Settings **Connected Devices** card displays live status and active transport for both devices.
- **Independent dual power control**: The top-right power button is tagged **BOX / TV** for separate control; **long-press** it to open the power menu (Box only, TV only, or both).
- **Works without an IR blaster**: Phones without an infrared emitter can still use all Wi-Fi smart TV and TV box features.

### 3. Voice Search, Quick Search & IME Fix
- **Phone-local voice search**: Tapping **Voice** launches Android's system `RecognizerIntent` directly (no `RECORD_AUDIO` permission, no Google Assistant hijack) and routes speech results to **YouTube / Spotify / Nuvio** search or any focused IME text field.
- **3-button quick search dialog**: Tapping **Search** supports text typing and in-dialog voice dictation, with side-by-side **`Nuvio Search`**, **`YouTube`**, and **`Spotify`** buttons plus a right-aligned **`Delete ⌫`** (`KEYCODE_DEL`) button that keeps the dialog open.
- **Android TV v2 IME counter fix**: Prevents `remote_ime_batch_edit` from overwriting `remote_ime_key_inject` counters (referenced from `tronikos/androidtvremote2` PR #51), fixing text injection in apps like Nuvio.

### 4. Brand Shortcuts, Live TV Binding & Login Links
- **27 built-in app presets & custom URIs**: Organized across 4 categories — **Streaming (9)** (Nuvio, YouTube, Netflix, Disney+, Prime Video, Apple TV+, Max, Twitch, Crunchyroll), **Taiwan Popular (9)** (Bilibili, Bahamut Anime, Hami Video, LINE TV, KKTV, friDay Video, iQIYI, MyVideo, Cable TV), **Media Library (5)** (Stremio, Plex, Jellyfin, Kodi, SmartTube), and **Music (4)** (Spotify, YouTube Music, Apple Music, KKBOX) — plus custom `appLink`, `keycode://`, `ir://`, and `market://launch?id=` URIs.
- **Customizable TV IR shortcut bar**: Add, remove, and reorder shortcuts on the TV IR tab using **15 selectable TV IR function codes** (Home, TV YouTube, Digital TV, Apps, HDMI 1–4, Netflix, Guide, V.Tools, Info, Sleep, AV, Exit).
- **Inline shortcut edit mode**: Tap **`✎`** to enable jiggle mode with drag-to-reorder and **`✕`** deletion.
- **Long-press Live / Cable TV binding**: Test and bind `KEYCODE_TV`, `KEYCODE_GUIDE`, `KEYCODE_LAST_CHANNEL`, `KEYCODE_TV_INPUT`, `KEYCODE_HOME`, or `ir://INPUT_TV_DIGITAL`, or **one-tap bind the currently detected foreground app** on your TV box.
- **Official OTT login links & local notes**: Long-press any OTT app pill (non-`keycode://`) to launch its official `https://` TV pairing/login page and save local sign-in notes strictly on-device.

### 5. Extended Controls, Multi-Brand IR & Community Databases
- **3-tab Extended Controls Sheet (top-right 4-square menu)**:
  - **Numpad / Extended Keys**: Discrete HDMI 1–4, Info / Sleep / V.Tools / Guide, TV YouTube / Netflix / Digital TV / Apps, Red / Green / Yellow / Blue keys, `0–9` numpad, AV / Exit, and Box Power / Wakeup / Search / Rewind / Play-Pause / Fast-Forward.
  - **IR Tester**: Test Panasonic 48-bit Kaseikyo common and candidate codes live, and fine-tune `AV → Down` macro steps and delays in ms.
  - **IR Backup**: Access full Nope Remote IR remote management, **custom IR remote layouts & buttons**, and **IR macros**.
- **Quick TV input source picker**: One-tap dialog for HDMI 1–4, Digital TV, and AV inputs.
- **Multi-brand device presets**: **8 TV brand presets** (Panasonic, Sony Bravia, Samsung, LG webOS, TCL / Xiaomi / Hisense, BenQ / Chimei / Sampo, Sharp AQUOS, Custom) and **8 TV box presets** (Google TV / Chromecast, NVIDIA Shield TV, Mi Box, Taiwan Android TV boxes, Apple TV IR, Chunghwa MOD, Custom, etc.).
- **14 IR protocol encoders**: NEC, NEC Extended, NEC 48k, NEC Samsung, Samsung20, Samsung36, Nokia32, Sony SIRC, RC5, RC6 Mode 0, Panasonic Kaseikyo-48, JVC, Denon, and Mitsubishi.
- **5 community IR databases**: In-app downloads for `probonopd/irdb`, `irext/database`, `ysard/mi_remote_database`, `Lucaslhm/Flipper-IRDB`, and `flipperdevices/IRDB`.

### 6. Custom Colors, Refresh Rate & Multi-Language
- **12 built-in color presets**: **6 Dark AMOLED** presets (AMOLED Black, Obsidian, Midnight Blue, Pine Green, Twilight Purple, Dark Crimson) and **6 Light** presets (Classic White, Silver Mist, Sky Blue, Lavender, Cherry Blossom, Mint White).
- **4-slot custom color picker**: Independently customize Background, Card, Text & Icons, and Accent via color picker or Hex input, with automatic contrast text and Edge-to-Edge system bar tinting.
- **5 refresh rate modes**: `Default / 60 / 90 / 120 / 144 Hz`.
- **4 languages**: **繁體中文**, **简体中文**, **English**, and **System Default**, updating shortcut names and category labels live.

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
