<div align="center">

<img src="assets/icon.png" width="104" alt="MySpotify">

# MySpotify — Android APK

**面向 Android 的原生 Spotify 播放器，界面提供西班牙语、英语、意大利语、日语、简体中文和繁体中文。**

[English](README.md) · [Español](README.es.md) · [Italiano](README.it.md) · [日本語](README.ja.md) · **简体中文** · [繁體中文](README.zh-TW.md)

[![下载 APK](https://img.shields.io/badge/%E4%B8%8B%E8%BD%BD-APK%20%C2%B7%2022.6%20MB-ef3b45?style=for-the-badge)](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3a6ea5?style=flat-square)](#要求)
[![arm64](https://img.shields.io/badge/CPU-arm64--v8a-555555?style=flat-square)](#要求)
[![AGPL-3.0](https://img.shields.io/badge/%E8%AE%B8%E5%8F%AF%E8%AF%81-AGPL--3.0-c2410c?style=flat-square)](LICENSE)

**[⬇ 下载 APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** · [安装](#安装) · [Read in English](README.md) · [源代码](#源代码)

</div>

本仓库把 **MySpotify 发布为 Android APK**。它与桌面版是同一个 Go + MyGo 播放器，在手机上原生运行，内置应用内音频引擎（Media3/ExoPlayer + 通过系统 `MediaDrm` 的 Widevine）。音乐在应用内播放：不会打开浏览器、WebView 或弹出窗口来播放歌曲。

## 下载

| 文件 | 大小 | 版本 |
|---|---|---|
| [`MySpotify-0.4.54-android-arm64.apk`](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk) | 22.6 MB | 0.4.54 |

<a id="要求"></a>

| | |
|---|---|
| 包名 | `dev.margbug.vinyl` |
| 版本 | 0.4.54 (versionCode 454) |
| CPU | arm64-v8a（64 位手机和平板） |
| 最低 Android | 8.0 Oreo (API 26) |
| 签名 | 调试密钥，供手动安装（不适用于 Google Play） |
| 界面语言 | 系统（跟随手机）、Español、English、简体中文、繁體中文、Italiano、日本語 — 默认西班牙语（设置 › 外观 › 语言） |

## 安装

### 在手机上（推荐）

1. 在手机上打开此页面并点击 **[下载 APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)**，或者通过 USB 把文件复制到手机。
2. 打开下载的文件：在通知里或 **文件** 应用中点击它。
3. 如果 Android 提示，请为你正在用来安装的浏览器或文件管理器允许 **安装未知应用**，然后点击 **安装**。
4. 如果因为签名冲突而拒绝安装（已安装同包名的其他版本，例如官方 MySpotify），请先卸载那个版本；它的设置会丢失。
5. 打开 **MySpotify**。不登录账号也可以浏览；想播放 Spotify 曲库时再登录 Spotify。本地音乐无需登录即可播放。

### 用 ADB（从电脑安装）

安装 [Android platform-tools](https://developer.android.com/tools/releases/platform-tools)，在手机上开启 USB 调试并连接电脑：

```
adb install -r MySpotify-0.4.54-android-arm64.apk
```

从电脑启动：

```
adb shell am start -n dev.margbug.vinyl/dev.mygo.MyGoActivity
```

再次执行同样的 `adb install -r` 会原地更新应用，保留设置、本地音乐权限和登录状态。

## APK 里有什么

- **应用内原生播放。** Media3/ExoPlayer 加 Widevine（通过系统的 `MediaDrm`）：不需要浏览器，也没有弹出窗口。播放时由前台服务保持后台和息屏播放；暂停或没有播放时，服务会停止并移除通知，Android 可以像对待普通后台应用一样关闭它。
- **通知栏和锁屏控制。** 封面、歌名、歌手、进度、上一首 / 播放暂停 / 下一首以及播放模式；耳机和媒体按键同样可用。
- **播放模式。** 顺序（列表顺序）、随机、全部重复（整个队列）和单曲循环（当前歌曲），在「正在播放」里的一个按钮中切换。
- **手机上的本地音乐。** 允许访问音乐和音频后，应用会列出设备上保存的所有音乐，无论放在哪里（包括 Android 文件夹选择器不允许选择的位置）；显示时长，拆分「歌手 - 歌名」格式的名称，并去掉「(128 kbps)」之类的码率后缀。文件就地播放，不复制：支持 MP3、FLAC、M4A、AAC、OGG、Opus、WAV、WMA、MKA 和 MP4。本地音乐无需登录。
- **六种界面语言加系统语言。** Español（默认）、English、Italiano、日本語、简体中文和繁體中文。日期、复数、西班牙语风格的紧凑数字和 Spotify 的标题都会跟随所选语言；可随时在 设置 › 外观 › 语言 中更改。
- **播放器及其页面**：首页、每日推荐、排行榜、搜索、播放列表、专辑、歌手、来自 LRCLIB 和 NetEase 的歌词（含翻译）、MV、播客、队列、电台、最近播放。
- **手机布局**：紧凑侧栏、两列快捷入口、堆叠标题、悬浮圆角播放条、带标签页和动态歌词的「正在播放」、自适应图标。
- **没有统计，也没有追踪。** 设置、登录状态和本地音乐权限都留在手机上。

## 源代码

这次构建的完整源码都在本仓库中：

| 路径 | 内容 |
|---|---|
| `internal/player/androidaudio/` | Android 音频引擎：`AudioPlayerPlugin.kt`（ExoPlayer + Widevine）、`AudioControls.kt`（MediaSession、元数据和状态）、`PlaybackService.kt`（前台服务和 MediaStyle 通知）、`LocalMusic.kt`（音频权限和 MediaStore 列表）以及 Go 绑定 `androidaudio.go` |
| `internal/app/` | 界面和页面；`ui_local.go`（本地音乐）、`ui_mode.go`（播放模式）、`language.go`（西班牙语选项和格式） |
| `internal/l10n/es.json` | 西班牙语词条（旁边还有其他五种语言） |
| `third_party/mygo/` | 通过 `go.mod` 里的 `replace` 使用的 [MyGo](https://github.com/egoist/mygo) 分支 |

构建 APK（Go 1.27.3 或更高、JDK 17 和 Android SDK）：

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

APK 输出到 `build.noindex/android/vinyl-0.4.54.apk`（分发时改名为 `MySpotify-0.4.54-android-arm64.apk`）。测试：`go test ./internal/...`。英文指南见 [README.md](README.md)，西班牙语指南见 [README.es.md](README.es.md)。

## 说明与免责声明

- MySpotify 是个人项目，和 Spotify 没有任何关系，也没有得到 Spotify 的认可。
- 它使用 Spotify 网页播放器的内部接口，而不是公开 API，Spotify 随时可能更改。这样使用 Spotify 很可能违反其使用条款，账号可能有被限制的风险。请只使用你自己的账号，风险自负。
- 播放 Spotify 曲库需要 Spotify 账号；APK 使用调试密钥签名，面向手动安装，不适用于 Google Play。
- 本地音乐无需 Spotify 也能继续播放；只有 Spotify 曲库、歌词和视频需要联网。

## 致谢与许可证

- 原项目：[margbug01/MySpotify](https://github.com/margbug01/MySpotify)。
- [MyGo](https://github.com/egoist/mygo)，Go 的原生界面框架；Android 播放使用 [Media3 / ExoPlayer](https://github.com/androidx/media)。
- 歌词来自 [LRCLIB](https://lrclib.net/) 和网易云音乐；`internal/player/web/hls.min.js` 中的 [hls.js](https://github.com/video-dev/hls.js)（Apache-2.0）。
- 西班牙语翻译和 Android 版由本仓库添加。

许可证遵循原项目，采用 [AGPL-3.0](LICENSE)。Spotify 是 Spotify AB 的商标；MySpotify 这个名字只说明它播放什么，与 Spotify 没有任何关系。
