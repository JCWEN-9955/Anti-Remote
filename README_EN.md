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

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/01_box_mode_dark.png" width="230" alt="1. TV box (dark)" /><br />
        <sub><strong>1. TV box (dark)</strong><br />Brand shortcuts, D-pad, power and back on the right</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/02_tv_ir_mode.png" width="230" alt="2. TV over infrared" /><br />
        <sub><strong>2. TV over infrared</strong><br />Input, exit and TV volume</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/03_smart_tv_wifi.png" width="230" alt="3. Smart TV over Wi-Fi" /><br />
        <sub><strong>3. Smart TV over Wi-Fi</strong><br />Android / Google TV, infrared one tap away</sub>
      </td>
    </tr>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/04_search_dialog.png" width="230" alt="4. Typing and search" /><br />
        <sub><strong>4. Typing and search</strong><br />Search Nuvio, YouTube or Spotify directly</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/05_settings_theme.png" width="230" alt="5. Theme and colors" /><br />
        <sub><strong>5. Theme and colors</strong><br />Presets, or four colors of your own</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/06_light_edit_mode.png" width="230" alt="6. Light theme and shortcut editing" /><br />
        <sub><strong>6. Light theme and shortcut editing</strong><br />Drag to reorder, tap ✕ to remove</sub>
      </td>
    </tr>
    <tr>
      <td align="center" colspan="3">
        <img src="docs/screenshots/07_landscape.png" width="620" alt="7. Landscape" /><br />
        <sub><strong>7. Landscape</strong><br />D-pad on the right, everything else on the left, no scrolling</sub>
      </td>
    </tr>
  </table>
</div>

---

## Quick Start

### 1. Install and pair
1. Download and install the APK from **[GitHub Releases](https://github.com/JCWEN-9955/Anti-Remote/releases/latest)** (Android 6.0 or later).
2. Connect your phone and TV to the same Wi-Fi, open the app and tap **Find device**.
3. Pick your device or enter its IP address, then enter the **6-character code** shown on the TV.

> Upgrading from 1.1.0 keeps pairings, shortcuts, remotes and macros.

### 2. Switch between devices
- The switch at the top selects **TV box** or **TV** and changes the TV input along with it. A **long press** only switches, without sending a signal.
- Tap the device name to change its brand, address, source of infrared codes, and the HDMI port of the box.
- For a TV that supports both, the header switches between Wi-Fi and infrared.

### 3. Voice and typing
- **Voice** uses the speech recognition of your phone and needs no microphone permission. The result goes to YouTube, Spotify, Nuvio or the text field, whichever is open on the TV.
- **Type** searches Nuvio, YouTube or Spotify directly, and can delete text on the TV.
- Nuvio has no link for searching. The app therefore reopens it at its home page and sends the text only once the search field is really there, which takes about 10 seconds. If that cannot be confirmed, it asks you to select the field and then sends the text.

### 4. Shortcuts
- **＋** at the end of the bar adds apps. **✎** lets you drag them to a new place or remove them.
- A **long press** on an app opens its official TV sign-in page and an account note. On "Cable TV" it lets you choose what the shortcut does.

### 5. More keys and the remote library
- **More** has the number pad, color keys, HDMI inputs, a key to wake up the box, an infrared tester and the **remote library**.
- The library holds infrared remotes for air conditioners, speakers, projectors and so on, further Wi-Fi TVs, and macros that send several keys in a row.

---

## Complete Feature List

### 1. The remote
- **Made for one hand**: the D-pad in the center, power and back on the right. Arrows, volume and channel repeat while held.
- **Nothing moves**: keys stay in place when the connection state, a message, the language or a device name changes.
- **Landscape and tablets**: every screen has a landscape layout. Small screens and large text work too.
- **Input switching**: goes to HDMI 1–4 directly, or steps through `Input → Down → OK` (count and delay adjustable). Six actions to choose from when returning to the TV.
- **Power menu**: the power key shows whether it is for the box or the TV. Long-press it to turn the TV, the box, or both on or off.
- **Volume keys of the phone**: control the TV or the box.

### 2. Wi-Fi and infrared
- **Android TV Remote v2**: automatic discovery, manual address, 6-character pairing code, automatic reconnection, keys sent in order.
- **Infrared**: separate built-in codes for Panasonic, Samsung, LG, Sony, Sharp, TCL / Hisense and Apple TV. Any other brand can use a remote from the library as its source.
- **Live state**: the settings show the connection of both devices. Tap one to change it.
- **Phones without an infrared emitter** can use everything that works over Wi-Fi.

### 3. App shortcuts
- **27 built-in apps**: streaming (9), popular in Taiwan (9), media library (5) and music (4), plus your own by link or package name.
- **Infrared shortcuts for the TV**: 15 functions to add, remove, reorder and rename.
- **Sign-in record**: mark for each app whether you are signed in, and note the account. It stays on the phone.
- **Cable TV**: opens live TV, the program guide, the previous channel, the input list, the home screen, the tuner of the TV, or the app that is open on the TV right now.

### 4. Remote library
- **5 community infrared databases**: `probonopd/irdb`, `irext/database`, `ysard/mi_remote_database`, `Lucaslhm/Flipper-IRDB` and `flipperdevices/IRDB`. They work offline once downloaded.
- **Create your own remote**: 18 protocol options, or paste a raw signal or Pronto code.
- **Layout editor**: drag keys, change the grid, or arrange automatically. Special layouts for cameras and lights.
- **Wi-Fi TVs**: with keys or as a touchpad.

### 5. Appearance and language
- **14 color presets** (7 dark, 7 light) and four colors of your own. Can follow the system or use the wallpaper colors.
- **Refresh rate**: automatic, 60, 90, 120 or 144 Hz.
- **Languages**: 繁體中文, 简体中文, English, or that of the system.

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
./gradlew :androidtv:testDebugUnitTest :app:testDebugUnitTest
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

- **No telemetry, ads or accounts**: your data stays on the phone and is left out of cloud backups.
- **Recognizes your TV**: after pairing, the app remembers the key of the TV. If another device answers at its address later, the app refuses to connect and asks you to pair again.
- **Protected pairing key**: the password of the key file is encrypted by the Android Keystore. Settings can delete all pairings at once.
- **Safe downloads**: HTTPS only, limits on size and number of files, no path traversal. A failed update keeps the database you had.
- **Least privilege**: no microphone permission, and unencrypted HTTP is turned off.

See [SECURITY.md](SECURITY.md) for details.

---

## License & Acknowledgments

- Licensed under **[GNU GPL-3.0](LICENCE)**.
- Forked and enhanced from **[monuk7735/nope-remote](https://github.com/monuk7735/nope-remote)** — thanks to the original author and contributors.
- Community IR databases: [probonopd/irdb](https://github.com/probonopd/irdb), [irext/database](https://github.com/irext/database), [ysard/mi_remote_database](https://github.com/ysard/mi_remote_database), [Lucaslhm/Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB), and [flipperdevices/IRDB](https://github.com/flipperdevices/IRDB).
- Android TV Remote v2 IME counter fix reference: [tronikos/androidtvremote2](https://github.com/tronikos/androidtvremote2).
