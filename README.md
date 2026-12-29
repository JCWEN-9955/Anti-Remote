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

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/01_box_mode_dark.png" width="230" alt="① 電視盒子（深色）" /><br />
        <sub><strong>① 電視盒子（深色）</strong><br />品牌捷徑・方向盤・右側電源與返回</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/02_tv_ir_mode.png" width="230" alt="② 電視紅外線" /><br />
        <sub><strong>② 電視紅外線</strong><br />輸入源・離開・電視音量</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/03_smart_tv_wifi.png" width="230" alt="③ 智慧電視 Wi-Fi" /><br />
        <sub><strong>③ 智慧電視 Wi-Fi</strong><br />Android／Google TV，可隨時改用紅外線</sub>
      </td>
    </tr>
    <tr>
      <td align="center" width="33%">
        <img src="docs/screenshots/04_search_dialog.png" width="230" alt="④ 打字與搜尋" /><br />
        <sub><strong>④ 打字與搜尋</strong><br />直接在 Nuvio／YouTube／Spotify 搜尋</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/05_settings_theme.png" width="230" alt="⑤ 主題與顏色" /><br />
        <sub><strong>⑤ 主題與顏色</strong><br />配色範本，或自訂四種顏色</sub>
      </td>
      <td align="center" width="33%">
        <img src="docs/screenshots/06_light_edit_mode.png" width="230" alt="⑥ 淺色主題與捷徑編輯" /><br />
        <sub><strong>⑥ 淺色主題與捷徑編輯</strong><br />拖曳換位・點 ✕ 移除</sub>
      </td>
    </tr>
    <tr>
      <td align="center" colspan="3">
        <img src="docs/screenshots/07_landscape.png" width="620" alt="⑦ 橫向" /><br />
        <sub><strong>⑦ 橫向</strong><br />方向盤在右，其餘按鍵在左，不需捲動</sub>
      </td>
    </tr>
  </table>
</div>

---

## 快速上手

### 1. 安裝與配對
1. 從 **[GitHub Releases](https://github.com/JCWEN-9955/Anti-Remote/releases/latest)** 下載並安裝 APK（Android 6.0 以上）。
2. 手機與電視連上同一個 Wi-Fi，開啟 App，點 **「尋找裝置」**。
3. 選擇找到的裝置，或輸入它的 IP 位址，再輸入電視畫面上的 **6 碼配對碼**。

> 從 1.1.0 升級會保留配對、捷徑、遙控器與巨集。

### 2. 切換裝置
- 上方切換 **電視盒子／電視**，App 會一併切換電視的輸入源。**長按** 則只切換，不發射訊號。
- 點裝置名稱可更改品牌、位址、紅外線碼來源，以及盒子接在哪個 HDMI。
- 電視同時支援 Wi-Fi 與紅外線時，可在標題列直接切換。

### 3. 語音與打字
- **語音** 使用手機內建的語音辨識，不需要麥克風權限。結果會自動送到電視上目前開啟的 YouTube、Spotify、Nuvio 或輸入框。
- **打字** 可直接在 Nuvio、YouTube、Spotify 搜尋，也可刪除電視上的文字。
- Nuvio 沒有搜尋連結，App 會先把它重新開啟到首頁，確認搜尋框真的出現後才送字，約需 10 秒。若無法確認，會請你選取搜尋框，再自動送字。

### 4. 捷徑
- 點捷徑列尾端的 **＋** 新增 App，點 **✎** 拖曳換位或移除。
- **長按** App 捷徑可開啟官方電視登入頁，並記下帳號備註。長按「第四台」可選擇它要做什麼。

### 5. 更多按鍵與遙控器庫
- **更多** 裡有數字鍵、色鍵、HDMI、喚醒盒子、紅外線測試，以及 **遙控器庫**。
- 遙控器庫可新增冷氣、音響、投影機等紅外線遙控器、其他 Wi-Fi 電視，以及一次發射多個按鍵的巨集。

---

## 完整功能總覽

### 1. 遙控畫面
- **單手操作**：方向盤居中，電源與返回在右側；按住方向鍵、音量與頻道會連續送出。
- **固定版面**：連線狀態、提示、語言或品牌名稱改變時，按鍵都不會移位。
- **橫向與平板**：所有畫面都有橫向版面；小螢幕與放大字體也適用。
- **輸入源連動**：切到盒子可直達 HDMI 1–4，或用 `輸入源 → 下 → OK` 逐步切換（次數與間隔可調）；切回電視有 6 種動作可選。
- **電源選單**：電源鍵會標示目前控制「盒」或「視」；長按可分別開關電視、盒子，或同時開關。
- **手機音量鍵**：可控制電視或盒子。

### 2. Wi-Fi 與紅外線
- **Android TV Remote v2**：自動搜尋、手動輸入位址、6 碼配對；斷線會自動重連，按鍵依序送出。
- **紅外線**：Panasonic、Samsung、LG、Sony、Sharp、TCL／Hisense 與 Apple TV 各有自己的內建碼；其他品牌可從遙控器庫選擇任何遙控器作為來源。
- **即時狀態**：設定頁會顯示兩台裝置的連線狀態，點一下即可調整。
- **沒有紅外線發射器的手機** 仍可使用所有 Wi-Fi 功能。

### 3. App 捷徑
- **27 款內建 App**：影音串流 9、台灣熱門 9、媒體庫 5、音樂 4，也可用連結或套件名稱自訂。
- **電視紅外線捷徑**：15 種功能鍵，可自由增減、排序與命名。
- **登入紀錄**：每個 App 可標記是否已登入並記下帳號，只存在手機。
- **第四台**：可設為電視直播鍵、節目表、上一個頻道、輸入源、盒子首頁、電視數位頻道，或電視上目前開啟的 App。

### 4. 遙控器庫
- **5 個社群紅外線資料庫**：`probonopd/irdb`、`irext/database`、`ysard/mi_remote_database`、`Lucaslhm/Flipper-IRDB`、`flipperdevices/IRDB`，下載後可離線使用。
- **自己建立遙控器**：18 種協定選項，也可貼上原始訊號或 Pronto 碼。
- **版面編輯**：拖曳換位、調整格線、自動排列；相機與燈具有專屬版面。
- **Wi-Fi 電視**：按鍵或觸控板兩種操作方式。

### 5. 外觀與語言
- **14 組配色**（深色、淺色各 7 組），四種顏色皆可自訂；可跟隨系統或使用桌布顏色。
- **更新率**：自動／60／90／120／144 Hz。
- **語言**：繁體中文、简体中文、English，或跟隨系統。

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
./gradlew :androidtv:testDebugUnitTest :app:testDebugUnitTest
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

- **無遙測、無廣告、無帳號**：資料只留在手機，不會上傳，也不納入雲端備份。
- **辨識電視身分**：配對後記住電視的金鑰；之後若有別的裝置在同一位址回應，App 會拒絕連線並要求重新配對。
- **配對金鑰受硬體保護**：金鑰檔的密碼由 Android Keystore 加密。可在設定中一次刪除所有配對。
- **安全下載**：只允許 HTTPS，限制檔案大小與數量、阻擋路徑穿越；更新失敗時保留原本的資料庫。
- **最小權限**：不需要麥克風權限；停用未加密的 HTTP。

詳情請參閱 [SECURITY.md](SECURITY.md)。

---

## 授權與致謝

- 本專案採用 **[GNU GPL-3.0](LICENCE)** 授權。
- 基於 **[monuk7735/nope-remote](https://github.com/monuk7735/nope-remote)** 改良製作，感謝原作者與所有貢獻者。
- 感謝社群紅外線碼庫：[probonopd/irdb](https://github.com/probonopd/irdb)、[irext/database](https://github.com/irext/database)、[ysard/mi_remote_database](https://github.com/ysard/mi_remote_database)、[Lucaslhm/Flipper-IRDB](https://github.com/Lucaslhm/Flipper-IRDB)、[flipperdevices/IRDB](https://github.com/flipperdevices/IRDB)。
- Android TV Remote v2 IME 計數器修復參考：[tronikos/androidtvremote2](https://github.com/tronikos/androidtvremote2)。
