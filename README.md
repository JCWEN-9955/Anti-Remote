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
3. 可點擊 **「掃描區網盒子 (mDNS)」** 自動搜尋，或手動輸入電視盒子／Android / Google TV 的區域網路 IP（確認手機與電視在同一個 Wi-Fi），點擊連線並輸入電視畫面顯示的 **6 碼十六進位配對碼**（埠號 `6467`）。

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

## 完整功能總覽

### 1. 雙模式整合遙控與單手操作
- **頂部滑動雙模式切換**：支援在 **「電視盒子」／「電視」** 間滑動切換並附連結脈衝動畫。
- **自動訊號源連動**：切至盒子可自動執行 **HDMI 1 直達碼** 或 **`AV → 下 → OK` 循環巨集**（可自訂下方向鍵次數與延遲毫秒）並喚醒盒子；切回電視支援 **6 種自訂動作**（電視主頁 Home、內建 YouTube、數位 TV、Apps、離開 Exit、輸入源 AV）。
- **智慧電視自動介面**：選擇支援 Wi-Fi 的 Android / Google TV 電視品牌後，電視頁自動切換為與盒子一致的智慧遙控介面，並支援設定獨立的電視 Wi-Fi IP。
- **單手操作版面**：中段動態置中圓形方向盤與對齊電源鍵的 `48dp` 返回鍵；左側**單格雙態靜音鍵**（自動切換靜音／開聲圖示）；底部固定三欄直條區（`CH ＋/－`｜`首頁／選單`｜`電視音量 ＋/－`）；內建觸覺震動回饋。
- **手機側邊實體音量鍵連動**：預設以手機側邊音量鍵直接控制**電視紅外線音量**，可於設定內切換為控制**盒子 Wi-Fi 音量**。

### 2. Wi-Fi（Android TV Remote v2）與紅外線雙傳輸控制
- **Android TV Remote v2 連線**：支援 **mDNS 區網自動掃描**與手動輸入 IP（埠號 `6466`／`6467`）、6 碼十六進位 PIN 配對與手動重新配對。
- **Wi-Fi／IR 即時切換備援**：點擊方向盤上方的控制膠囊（⇄）即可隨時在 Wi-Fi 與紅外線間切換；設定頁「連線與裝置」狀態卡會即時顯示兩台裝置的連線狀態與傳輸模式。
- **雙裝置獨立電源控制**：右上角電源鍵依目前模式標示 **`盒`／`視`** 分開控制；**長按電源鍵**可開啟雙控選單（單獨開關盒子／單獨開關電視／同時開關兩者）。
- **免紅外線裝置相容**：即使手機沒有內建紅外線發射器，仍可完整使用 Wi-Fi 智慧電視與盒子控制功能。

### 3. 語音直搜、打字快搜與 IME 修復
- **手機本機語音直搜**：點擊底部 **「語音輸入」** 直接啟動系統內建語音辨識（不需 `RECORD_AUDIO` 權限、不被 Google 助理劫持），辨識後依目前前景 App 自動路由至 **YouTube / Spotify / Nuvio** 搜尋結果或焦點輸入框。
- **三鍵快搜對話框**：點擊底部 **「打字搜尋」** 支援中英文輸入與對話框內語音填入，並列 **`Nuvio 搜尋` / `搜 YouTube` / `Spotify 搜尋`** 三顆一鍵搜尋鍵，右側附 **`刪字 ⌫`**（`KEYCODE_DEL`，保持視窗開啟方便連續編輯）。
- **遠端 IME 計數器修復**：修正 `remote_ime_batch_edit` 覆蓋 `remote_ime_key_inject` 計數器問題（參考 `tronikos/androidtvremote2` PR #51），解決 Nuvio 等 App 無法接收遠端輸入文字的問題。

### 4. 品牌快捷列、第四台綁定與官方登入捷徑
- **27 款常用 App 預設與自訂 URI**：涵蓋 4 大分類——**影音串流（9 款）**（Nuvio、YouTube、Netflix、Disney+、Prime Video、Apple TV+、Max、Twitch、Crunchyroll）、**台灣熱門（9 款）**（Bilibili、動畫瘋、Hami Video、LINE TV、KKTV、friDay 影音、愛奇藝、MyVideo、第四台）、**媒體庫（5 款）**（Stremio、Plex、Jellyfin、Kodi、SmartTube）、**音樂（4 款）**（Spotify、YouTube Music、Apple Music、KKBOX）；同時支援自訂 `appLink`、`keycode://`、`ir://` 與 `market://launch?id=`。
- **電視紅外線快捷列自訂**：電視 IR 頁快捷列同樣支援自由增減與排序，內建 **15 種電視紅外線功能碼**（電視主頁、電視 YT、數位 TV、Apps、HDMI 1–4、Netflix、節目表、V.Tools、資訊、睡眠、AV、離開）。
- **原地快捷編輯模式**：點擊 **`✎`** 進入晃動編輯模式，支援長按拖曳換位與右上角 **`✕`** 刪除。
- **第四台快捷鍵長按設定**：長按「第四台」可測試並切換 `KEYCODE_TV`、`KEYCODE_GUIDE`、`KEYCODE_LAST_CHANNEL`、`KEYCODE_TV_INPUT`、`KEYCODE_HOME` 或 `ir://INPUT_TV_DIGITAL`；亦會自動偵測盒子目前前景 App 並支援**一鍵綁定**。
- **官方登入頁捷徑與帳號備註**：長按任一 OTT App 快捷膠囊（非 `keycode://`）可開啟官方 `https://` 電視登入／配對網頁，並於本機記錄登入狀態與帳號備註（僅存本機，不會上傳）。

### 5. 擴充控制、多品牌紅外線與社群碼庫
- **擴充選單三大分頁（右上角四宮格）**：
  - **數字／擴充鍵**：HDMI 1–4 直達、資訊／睡眠／V.Tools／節目表、電視 YT／Netflix／數位 TV／Apps、紅綠黃藍色鍵、`0–9` 數字鍵盤、AV／離開，以及盒子電源／喚醒／搜尋／倒轉／播放暫停／快轉。
  - **IR 試碼器**：內建 Panasonic 48-bit Kaseikyo 常用與候選碼實測，並可即時調整 `AV → 下` 循環步數與巨集延遲毫秒。
  - **紅外線備援**：整合原版 Nope Remote 的完整紅外線遙控管理、**自訂紅外線遙控版面與按鍵**、以及**自訂紅外線巨集**功能。
- **電視輸入源快速選單**：一鍵叫出 HDMI 1–4、數位電視與 AV 訊號源選單。
- **多品牌裝置預設**：內建 **8 種電視品牌預設**（Panasonic、Sony Bravia、Samsung、LG webOS、TCL／小米／海信、BenQ／奇美／聲寶、Sharp AQUOS、自訂）與 **8 種電視盒子預設**（Google TV／Chromecast、NVIDIA Shield TV、小米盒子、台灣常見 Android TV 機上盒、Apple TV IR、中華電信 MOD、自訂裝置等）。
- **14 種紅外線協定引擎**：支援 NEC、NEC Extended、NEC 48k、NEC Samsung、Samsung20、Samsung36、Nokia32、Sony SIRC、RC5、RC6 Mode 0、Panasonic Kaseikyo-48、JVC、Denon、Mitsubishi。
- **5 大社群紅外線碼庫下載**：支援線上下載 `probonopd/irdb`、`irext/database`、`ysard/mi_remote_database`、`Lucaslhm/Flipper-IRDB` 與 `flipperdevices/IRDB`。

### 6. 外觀調色、螢幕更新率與多語系
- **12 組內建配色預設**：深色 AMOLED **6 組**（AMOLED 純黑、曜石炭、午夜藍、墨松綠、暮光紫、暗緋紅）與淺色主題 **6 組**（純白經典、霧銀灰、晴空藍、薰衣草、櫻花粉、薄荷白）。
- **4 槽位自由調色盤**：可分別自訂背景、圖卡、文字和圖標、強調色彩（支援取色盤與 Hex 色碼輸入），並自動計算高對比文字與 Edge-to-Edge 狀態列／導覽列反色。
- **5 段更新頻率**：支援依裝置切換 `預設 / 60 / 90 / 120 / 144 Hz`。
- **4 種介面語言**：支援 **繁體中文 / 简体中文 / English / 跟隨系統**，快捷鍵名稱與分類標籤即時同步切換。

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
