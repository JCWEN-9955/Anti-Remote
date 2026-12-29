<img src="fastlane/metadata/android/en-US/images/icon.png" width="140" alt="Anti-Remote icon" align="left" />

<div>
  <h1>Anti-Remote</h1>
  <p>
    <strong>整合型電視與電視盒子遙控器（Android TV Wi-Fi v2 &amp; IR Blaster）</strong><br>
    A unified Material 3 / AMOLED Android remote control app combining Wi-Fi control (Android TV Remote Protocol v2) and built-in Infrared (IR) blaster support in a single clean interface.
  </p>
</div>

<br clear="left"/>

## 重點特色 / Features

- **雙模式整合遙控（TV Box + TV）**：滑動切換電視盒子與電視，支援連線狀態脈衝動畫與獨立電源控制（長按電源可單獨或同時開關）。
- **Android TV / Google TV Wi-Fi 控制**：支援 6466 / 6467 TLS 6 碼配對、自動重連、方向鍵與頻道／音量控制；若電視本身為 Android / Google TV 並以 Wi-Fi 連線，電視頁自動切換為智慧遙控介面。
- **語音直搜與 IME 文字輸入修復**：
  - 修正 Android TV Remote v2 的 `remote_ime_batch_edit` 覆蓋 `remote_ime_key_inject` 計數器問題（參考上游 `tronikos/androidtvremote2` PR #51），解決 Nuvio 等 App 無法輸入的問題。
  - 直接呼叫手機內建語音辨識（`RecognizerIntent`），依前景 App 自動路由至 **YouTube / Spotify / Nuvio** 搜尋結果或一般輸入框。
  - 內建 `Nuvio 搜尋`、`搜 YouTube`、`Spotify 搜尋` 並排快搜按鈕與 `刪字 ⌫` 按鈕。
- **紅外線 IR 萬用遙控**：支援 Panasonic 48-bit Kaseikyo（含 HDMI 1–4 直達碼）與多品牌紅外線碼組及社群 IR 資料庫下載。
- **自訂品牌快捷列（27 款預設 + 原地編輯）**：支援長按帳號／官方登入頁、原地晃動編輯（拖曳排序／刪除／新增）、多語系標籤自動切換。
- **AMOLED 外觀與多語系**：支援繁體中文、简体中文、English、跟隨系統、自訂深／淺色票與更新頻率（預設／60／90／120／144 Hz）。

## 安裝與建置 / Build from Source

### 直接下載 APK
前往 **[GitHub Releases](https://github.com/JCWEN-9955/anti-remote/releases/latest)** 下載最新 APK 直接安裝（Android 6.0+）。

### 環境需求
- Android SDK 36 / JDK 17
- Minimum Android version: Android 6.0 (API 23)
- 紅外線功能需搭配具備內建 IR 發射器的手機（Wi-Fi 控制不需 IR）

### 建置指令

```bash
git clone https://github.com/JCWEN-9955/anti-remote.git
cd anti-remote
./gradlew :app:assembleDebug
```

> 建議開啟後至 **設定 → 連線與裝置 → 連線 IP、巨集與進階設定** 填入你的 Android TV / 電視盒子區域網路 IP 並完成 6 碼配對。

## 安全性與隱私 / Security & Privacy

- **無遙測、無廣告、無雲端帳號**：所有 IP、自訂快捷鍵、配對憑證皆僅存於本機。
- **已關閉系統備份（`android:allowBackup="false"`）**：避免配對私鑰與本機紀錄遭雲端或 ADB 備份匯出。
- **下載服務防護**：`RepoDownloadService` 已設為 `android:exported="false"`，並強制 HTTPS 與目錄路徑穿越（Path Traversal）檢查。
- **最小權限原則**：移除未使用的 `RECORD_AUDIO` 權限，語音輸入委由系統語音辨識介面處理。
- **HTTPS 登入頁檢查**：官方電視登入／配對連結僅允許 `https://`。

詳情請見 [SECURITY.md](SECURITY.md)。

## 授權與致謝 / License & Acknowledgments

- 本專案採用 **[GNU GPL-3.0](LICENCE)** 授權。
- 基於 **[monuk7735/nope-remote](https://github.com/monuk7735/nope-remote)** 改良製作，感謝原作者與所有貢獻者。
- 紅外線碼庫感謝社群專案：[probonopd/irdb](https://github.com/probonopd/irdb)、[irext/database](https://github.com/irext/database)、[ysard/mi_remote_database](https://github.com/ysard/mi_remote_database)、[Lucaslhm/Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB)、[flipperdevices/IRDB](https://github.com/flipperdevices/IRDB)。
- Android TV Remote v2 IME 計數器處理參考：[tronikos/androidtvremote2](https://github.com/tronikos/androidtvremote2)。
