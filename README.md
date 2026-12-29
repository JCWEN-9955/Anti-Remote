<div align="center">

  <img src="fastlane/metadata/android/en-US/images/icon.png" width="116" alt="Anti-Remote Logo" />

  <h1>Anti-Remote</h1>

  <p>
    <strong>繁體中文</strong> &nbsp;|&nbsp; <a href="README_EN.md">English</a>
  </p>

  <p>
    <strong>整合型電視與電視盒子遙控器（Android TV Wi-Fi v2 &amp; IR Blaster）</strong><br />
    一隻手機搞定 Android / Google TV 區域網路 Wi-Fi 控制與傳統紅外線電視，專為 AMOLED 單手操作打造的現代化 Material 3 遙控器。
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
      <img src="https://img.shields.io/badge/%E2%AC%87%EF%B8%8F_%E4%B8%8B%E8%BC%89%E6%9C%80%E6%96%B0_APK-GitHub_Releases-111827?style=for-the-badge" height="36" alt="下載最新 APK" />
    </a>
  </p>

</div>

---

## 介面預覽

> 以下畫面由 Anti-Remote 互動介面模擬器以 2× 高解析度擷取（預設 `40dp` Logo）。

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/01_box_mode_dark.png" width="230" alt="電視盒子模式（AMOLED 深色）" /><br />
        <sub><strong>① 電視盒子模式（AMOLED 深色）</strong><br />品牌快捷列・置中方向盤・右上返回鍵</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/02_tv_ir_mode.png" width="230" alt="電視紅外線模式（IR）" /><br />
        <sub><strong>② 電視紅外線模式（IR）</strong><br />輸入源 HDMI 1–4・離開・電視音量</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/03_smart_tv_wifi.png" width="230" alt="智慧電視 Wi-Fi 模式" /><br />
        <sub><strong>③ 智慧電視 Wi-Fi 模式</strong><br />Android / Google TV 自動套用智慧介面</sub>
      </td>
    </tr>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/04_search_dialog.png" width="230" alt="打字／語音快搜對話框" /><br />
        <sub><strong>④ 打字／語音快搜對話框</strong><br />Nuvio / YouTube / Spotify 一鍵搜・右側刪字</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/05_settings_theme.png" width="230" alt="設定與主題調色盤" /><br />
        <sub><strong>⑤ 自訂主題調色盤</strong><br />背景・圖卡・文字・強調色自由調整</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/06_light_edit_mode.png" width="230" alt="淺色主題與快捷原地編輯" /><br />
        <sub><strong>⑥ 淺色主題＋快捷編輯模式</strong><br />原地晃動拖曳換位・右上 ✕ 刪除</sub>
      </td>
    </tr>
  </table>
</div>

---

## 快速上手教學（5 步驟）

### 步驟 1：安裝 APK 與 6 碼配對
1. 前往 **[GitHub Releases](https://github.com/JCWEN-9955/Anti-Remote/releases/latest)** 下載並安裝最新版的 Anti-Remote APK（支援 Android 6.0+）。
2. 開啟 App 後點擊右上角 **設定（齒輪）→ 連線與裝置 → 連線 IP、巨集與進階設定**。
3. 輸入電視盒子或 Android / Google TV 的區域網路 IP（確認手機與電視在同一個 Wi-Fi），點擊連線並輸入電視畫面顯示的 **6 碼十六進位配對碼**（埠號 `6467`）。

> 若從舊測試版 `com.wen.integrated.remote` 升級到 `v1.0.0`（`com.antiremote.app`），會視為新 App，請重新完成一次 6 碼配對後再移除舊測試版。

### 步驟 2：語音直搜與三鍵快搜
- 點擊底部 **「語音輸入」** 會直接啟動手機內建語音辨識（不透過 Google 助理 hijack），辨識完畢自動依前景 App 路由至 **YouTube / Spotify / Nuvio** 搜尋結果或一般輸入框。
- 點擊 **「打字搜尋」** 開啟快搜視窗（如圖 ④），輸入關鍵字後可一鍵點 **`Nuvio 搜尋` / `搜 YouTube` / `Spotify 搜尋`**，或按右側 **`刪字 ⌫`** 刪除字元（保持視窗開啟）。

### 步驟 3：自訂品牌快捷列與帳號登入
- 快捷列支援左右滑動，內建 **27 款常用 App 預設**（含 `Nuvio`、`YouTube`、`Spotify`、`第四台` 等）。
- 點擊列尾 **`＋`** 新增 App 或自訂 URI；點擊 **`✎`** 進入原地編輯模式（如圖 ⑥），可拖曳排序或點右上 **`✕`** 刪除。
- 平時 **長按** App 快捷膠囊（非系統 `keycode://` 快捷鍵），可開啟該 App 的官方電視配對／登入網頁與帳號紀錄。

### 步驟 4：雙模式切換、Wi-Fi／IR 備援與電源控制
- 頂部滑動切換 **「電視盒子」／「電視」**（如圖 ①②）；選擇支援 Wi-Fi 的 Android / Google TV 品牌（如 Sony、TCL）時，電視頁會自動切換為智慧遙控介面（如圖 ③）。
- 點擊方向盤上方的控制膠囊（⇄）可即時在 **Wi-Fi / 紅外線** 間切換。
- 右上角電源鍵依目前模式標示 **`盒` / `視`** 分開控制；**長按電源鍵** 可叫出雙控選單（單獨開關盒子、單獨開關電視，或同時開關）。

### 步驟 5：外觀調色、更新頻率與多語系
- 前往 **設定 → 外觀** 可切換 **深色主題 (AMOLED)** / **淺色主題**、開啟 **主題顏色** 調色盤（如圖 ⑤）、調整 **應用程式更新頻率**（預設／60／90／120／144 Hz）。
- 支援 **繁體中文 / 简体中文 / English / 跟隨系統**，快捷鍵名稱與分類標籤皆會即時同步切換。

---

## 核心特色

- **雙模式單手佈局**：頂部滑動切換、中段動態置中圓形方向盤與對齊電源鍵的 `48dp` 返回鍵、底部固定三欄直條區（`CH ＋/－`｜`首頁／選單`｜`電視音量 ＋/－`）。
- **Android TV Remote v2 IME 修復**：修正 `remote_ime_batch_edit` 覆蓋 `remote_ime_key_inject` 計數器問題（參考 `tronikos/androidtvremote2` PR #51），解決 Nuvio 等 App 無法接收遠端文字的問題。
- **紅外線 IR 萬用遙控**：支援 Panasonic 48-bit Kaseikyo（含 HDMI 1–4 直達碼）與多品牌 IR 碼組及社群資料庫下載（無 IR 發射器的手機仍可完整使用 Wi-Fi 模式）。
- **完整擴充選單**：右上角四宮格選單收錄播放控制（倒轉／播放暫停／快轉）、數字鍵盤、色鍵、HDMI 直達與紅外線試碼器。

---

## 從原始碼建置

### 環境需求
- JDK 17、Android SDK 36
- Minimum Android version：Android 6.0（API 23）

```bash
git clone https://github.com/JCWEN-9955/Anti-Remote.git
cd Anti-Remote
./gradlew :app:assembleDebug
```

執行單元測試與程式碼格式化：

```bash
./gradlew spotlessApply
./gradlew :androidtv:testDebugUnitTest :app:testDebugUnitTest \
  --tests "com.monuk7735.nope.remote.PanasonicProtocolTest" \
  --tests "com.monuk7735.nope.remote.IntegratedRemotePrefsTest"
```

### Release 簽名與鑰匙保管

1. 使用 `keytool` 在 **repo 目錄外** 產生正式版 Release Keystore（建議 PKCS12、RSA 4096-bit、有效期限 25 年以上）：

```bash
keytool -genkeypair -v \
  -storetype PKCS12 \
  -keystore ../anti-remote-release.jks \
  -alias anti-remote \
  -keyalg RSA \
  -keysize 4096 \
  -validity 10000
```

2. 複製範本檔並填入路徑、別名與密碼（Windows 路徑請使用正斜線 `/`）：

```bash
cp keystore.properties.example keystore.properties
```

3. 建置已簽名的 Release APK 並驗證簽章（未設定 `keystore.properties` 時不會自動退回 debug 簽章）：

```bash
./gradlew :app:assembleRelease
# 產出路徑：app/build/outputs/apk/release/app-release.apk
apksigner verify --print-certs app/build/outputs/apk/release/app-release.apk
```

> [!WARNING]
> **鑰匙保管提醒**：請妥善保存 `.jks` 鑰匙檔與密碼，並做好 **異地備份**。一旦遺失正式簽名金鑰，將無法為已安裝的使用者發佈覆蓋更新；`.jks`、`.keystore` 與 `keystore.properties` 已加入 `.gitignore`，**切勿 commit 進 Git 或貼到對話中**。

---

## 安全性與隱私

- **無遙測、無廣告、無雲端帳號**：所有 IP、自訂快捷鍵與配對憑證僅儲存於本機裝置。
- **停用系統備份（`android:allowBackup="false"`）**：防止 6467 配對私鑰與本機紀錄遭雲端或 ADB 備份匯出。
- **配對憑證隨機密碼保護**：`androidtv_keystore.p12` 使用每安裝獨立產生的 256-bit `SecureRandom` 密碼（存於 app 私有目錄 `0600` 權限），原始碼無硬編碼密碼；Android TV v2 區網 TLS（`trust-all`）與公開紅外線碼庫解碼說明請見 `SECURITY.md`。
- **下載服務安全防護**：`RepoDownloadService` 設為 `android:exported="false"`，並強制 `https://` 與目錄路徑穿越（Zip / Tar Slip）檢查。
- **最小權限與外部連結驗證**：已移除未使用的 `RECORD_AUDIO` 權限；官方登入捷徑僅允許 `https://`。

詳情請參閱 [SECURITY.md](SECURITY.md)。

---

## 授權與致謝

- 本專案採用 **[GNU GPL-3.0](LICENCE)** 授權。
- 基於 **[monuk7735/nope-remote](https://github.com/monuk7735/nope-remote)** 改良製作，感謝原作者與所有貢獻者。
- 感謝社群紅外線碼庫：[probonopd/irdb](https://github.com/probonopd/irdb)、[irext/database](https://github.com/irext/database)、[ysard/mi_remote_database](https://github.com/ysard/mi_remote_database)、[Lucaslhm/Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB)、[flipperdevices/IRDB](https://github.com/flipperdevices/IRDB)。
- Android TV Remote v2 IME 計數器修復參考：[tronikos/androidtvremote2](https://github.com/tronikos/androidtvremote2)。
