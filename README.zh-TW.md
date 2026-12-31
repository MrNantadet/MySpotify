<div align="center">

<img src="assets/icon.png" width="104" alt="MySpotify">

# MySpotify — Android APK

**專為 Android 打造的原生 Spotify 播放器，介面提供西班牙文、英文、義大利文、日文、簡體中文與繁體中文。**

[English](README.md) · [Español](README.es.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · **繁體中文**

[![下載 APK](https://img.shields.io/badge/%E4%B8%8B%E8%BC%89-APK%20%C2%B7%2022.6%20MB-ef3b45?style=for-the-badge)](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3a6ea5?style=flat-square)](#需求)
[![arm64](https://img.shields.io/badge/CPU-arm64--v8a-555555?style=flat-square)](#需求)
[![AGPL-3.0](https://img.shields.io/badge/%E6%8E%88%E6%AC%8A-AGPL--3.0-c2410c?style=flat-square)](LICENSE)

**[⬇ 下載 APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** · [安裝](#安裝) · [Read in English](README.md) · [原始碼](#原始碼)

</div>

本儲存庫將 **MySpotify 以 Android APK 形式發佈**。它與桌面版是同一個 Go + MyGo 播放器，在手機上原生執行，內建應用程式內的音訊引擎（Media3/ExoPlayer + 透過系統 `MediaDrm` 的 Widevine）。音樂在應用程式內播放：不會為了播放歌曲而開啟瀏覽器、WebView 或彈出視窗。

## 下載

| 檔案 | 大小 | 版本 |
|---|---|---|
| [`MySpotify-0.4.54-android-arm64.apk`](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk) | 22.6 MB | 0.4.54 |

<a id="需求"></a>

| | |
|---|---|
| 套件 | `dev.margbug.vinyl` |
| 版本 | 0.4.54 (versionCode 454) |
| CPU | arm64-v8a（64 位元手機與平板） |
| 最低 Android | 8.0 Oreo (API 26) |
| 簽章 | 偵錯金鑰，供手動安裝（不適用於 Google Play） |
| 介面語言 | 系統（跟隨手機）、Español、English、简体中文、繁體中文、Italiano、日本語 — 預設西班牙文（設定 › 外觀 › 語言） |

## 安裝

### 在手機上（建議）

1. 在手機上開啟此頁面並點選 **[下載 APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)**，或透過 USB 將檔案複製到手機。
2. 開啟下載的檔案：在通知中或 **檔案** 應用程式裡點選它。
3. 如果 Android 詢問，請為你正在用來安裝的瀏覽器或檔案管理員允許 **安裝不明應用程式**，然後點選 **安裝**。
4. 如果因為簽章衝突而拒絕安裝（已安裝相同套件的其他版本，例如官方 MySpotify），請先解除安裝該版本；它的設定會遺失。
5. 開啟 **MySpotify**。不登入帳號也能瀏覽；想播放 Spotify 曲庫時再登入 Spotify。本機音樂無需登入即可播放。

### 使用 ADB（從電腦安裝）

安裝 [Android platform-tools](https://developer.android.com/tools/releases/platform-tools)，在手機上開啟 USB 偵錯並連接電腦：

```
adb install -r MySpotify-0.4.54-android-arm64.apk
```

從電腦啟動：

```
adb shell am start -n dev.margbug.vinyl/dev.mygo.MyGoActivity
```

再次執行同樣的 `adb install -r` 會就地更新應用程式，保留設定、本機音樂權限與登入狀態。

## APK 裡有什麼

- **應用程式內原生播放。** Media3/ExoPlayer 加上 Widevine（透過系統的 `MediaDrm`）：不需要瀏覽器，也沒有彈出視窗。播放時由前景服務維持背景與關螢幕播放；暫停或沒有播放時，服務會停止並移除通知，Android 可以像對待一般背景應用程式一樣關閉它。
- **通知列與鎖定畫面控制。** 封面、歌名、歌手、進度、上一首 / 播放暫停 / 下一首以及播放模式；耳機與媒體按鍵同樣可用。
- **播放模式。** 順序（清單順序）、隨機、全部重複（整個佇列）與單曲循環（目前歌曲），在「正在播放」裡的一個按鈕中切換。
- **手機上的本機音樂。** 允許存取音樂與音訊後，應用程式會列出裝置上儲存的所有音樂，不管放在哪裡（包括 Android 資料夾選擇器不允許選取的位置）；顯示長度、拆分「歌手 - 歌名」格式的名稱，並去掉「(128 kbps)」之類的位元率後綴。檔案就地播放，不複製：支援 MP3、FLAC、M4A、AAC、OGG、Opus、WAV、WMA、MKA 與 MP4。本機音樂無需登入。
- **六種介面語言加系統語言。** Español（預設）、English、Italiano、日本語、简体中文與繁體中文。日期、複數、西班牙文風格的精簡數字和 Spotify 的標題都會跟隨所選語言；可隨時在 設定 › 外觀 › 語言 中更改。
- **播放器及其頁面**：首頁、每日推薦、排行榜、搜尋、播放清單、專輯、歌手、來自 LRCLIB 與 NetEase 的歌詞（含翻譯）、MV、Podcast、佇列、電台、最近播放。
- **手機版面**：精簡側欄、兩欄捷徑、堆疊標題、懸浮圓角播放列、含分頁與動態歌詞的「正在播放」、自適應圖示。
- **沒有統計，也沒有追蹤。** 設定、登入狀態與本機音樂權限都留在手機上。

## 原始碼

這次建置的完整原始碼都在本儲存庫中：

| 路徑 | 內容 |
|---|---|
| `internal/player/androidaudio/` | Android 音訊引擎：`AudioPlayerPlugin.kt`（ExoPlayer + Widevine）、`AudioControls.kt`（MediaSession、中繼資料與狀態）、`PlaybackService.kt`（前景服務與 MediaStyle 通知）、`LocalMusic.kt`（音訊權限與 MediaStore 清單）以及 Go 繫結 `androidaudio.go` |
| `internal/app/` | 介面與頁面；`ui_local.go`（本機音樂）、`ui_mode.go`（播放模式）、`language.go`（西班牙文選項與格式） |
| `internal/l10n/es.json` | 西班牙文詞條（旁邊還有其他五種語言） |
| `third_party/mygo/` | 透過 `go.mod` 的 `replace` 使用的 [MyGo](https://github.com/egoist/mygo) 分支 |

建置 APK（Go 1.27.3 或更新、JDK 17 與 Android SDK）：

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

APK 輸出到 `build.noindex/android/vinyl-0.4.54.apk`（發佈時改名為 `MySpotify-0.4.54-android-arm64.apk`）。測試：`go test ./internal/...`。英文指南見 [README.md](README.md)，西班牙文指南見 [README.es.md](README.es.md)。

## 說明與免責聲明

- MySpotify 是個人專案，和 Spotify 沒有任何關係，也沒有得到 Spotify 的認可。
- 它使用 Spotify 網頁播放器的內部介面，而不是公開 API，Spotify 隨時可能變更。這樣使用 Spotify 很可能違反其使用條款，帳號可能有被限制的風險。請只使用你自己的帳號，風險自負。
- 播放 Spotify 曲庫需要 Spotify 帳號；APK 使用偵錯金鑰簽章，面向手動安裝，不適用於 Google Play。
- 本機音樂無需 Spotify 也能繼續播放；只有 Spotify 曲庫、歌詞與影片需要網路。

## 致謝與授權

- 原專案：[margbug01/MySpotify](https://github.com/margbug01/MySpotify)。
- [MyGo](https://github.com/egoist/mygo)，Go 的原生介面框架；Android 播放使用 [Media3 / ExoPlayer](https://github.com/androidx/media)。
- 歌詞來自 [LRCLIB](https://lrclib.net/) 與網易雲音樂；`internal/player/web/hls.min.js` 中的 [hls.js](https://github.com/video-dev/hls.js)（Apache-2.0）。
- 西班牙文翻譯與 Android 版由本儲存庫加入。

授權遵循原專案，採用 [AGPL-3.0](LICENSE)。Spotify 是 Spotify AB 的商標；MySpotify 這個名稱只說明它播放什麼，與 Spotify 沒有任何關係。
