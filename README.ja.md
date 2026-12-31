<div align="center">

<img src="assets/icon.png" width="104" alt="MySpotify">

# MySpotify — Android APK

**Android 向けのネイティブ Spotify プレーヤー。インターフェースはスペイン語、英語、イタリア語、日本語、簡体字中国語、繁体字中国語。**

[English](README.md) · [Español](README.es.md) · [Italiano](README.it.md) · **日本語** · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[![APK をダウンロード](https://img.shields.io/badge/%E3%83%80%E3%82%A6%E3%83%B3%E3%83%AD%E3%83%BC%E3%83%89-APK%20%C2%B7%2022.6%20MB-ef3b45?style=for-the-badge)](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3a6ea5?style=flat-square)](#要件)
[![arm64](https://img.shields.io/badge/CPU-arm64--v8a-555555?style=flat-square)](#要件)
[![AGPL-3.0](https://img.shields.io/badge/%E3%83%A9%E3%82%A4%E3%82%BB%E3%83%B3%E3%82%B9-AGPL--3.0-c2410c?style=flat-square)](LICENSE)

**[⬇ APK をダウンロード](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** · [インストール](#インストール) · [Read in English](README.md) · [ソースコード](#ソースコード)

</div>

このリポジトリは **MySpotify を Android APK として公開**しています。デスクトップ版と同じ Go + MyGo のプレーヤーを、アプリ内蔵のオーディオエンジン（Media3/ExoPlayer + システムの `MediaDrm` による Widevine）で Android 上でネイティブに動かしたものです。音楽はアプリの中で再生されます。曲を再生するためにブラウザーや WebView、ポップアップウインドウは開きません。

## ダウンロード

| ファイル | サイズ | バージョン |
|---|---|---|
| [`MySpotify-0.4.54-android-arm64.apk`](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk) | 22.6 MB | 0.4.54 |

<a id="要件"></a>

| | |
|---|---|
| パッケージ | `dev.margbug.vinyl` |
| バージョン | 0.4.54 (versionCode 454) |
| CPU | arm64-v8a（64 ビットのスマートフォンとタブレット） |
| 最低 Android | 8.0 Oreo (API 26) |
| 署名 | デバッグ鍵。手動でのインストール用（Google Play 用ではありません） |
| 対応言語 | システム（端末の言語に従う）、Español、English、简体中文、繁體中文、Italiano、日本語 — 既定はスペイン語（設定 › 外観 › 言語） |

## インストール

### スマートフォンで（おすすめ）

1. スマートフォンでこのページを開き、**[APK をダウンロード](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** をタップするか、USB でファイルを端末にコピーします。
2. ダウンロードしたファイルを開きます。通知か **ファイル** アプリでタップしてください。
3. Android が求めたら、インストール元のブラウザーやファイル管理アプリに **提供元不明のアプリをインストール** を許可し、**インストール** をタップします。
4. 署名の不一致でインストールが拒否された場合（同じパッケージの別ビルド、たとえば公式 MySpotify が入っている場合）、先にそちらをアンインストールしてください。その設定は失われます。
5. **MySpotify** を開きます。アカウントなしで見て回れます。Spotify のカタログを再生したいときに Spotify にログインしてください。ローカル音楽はログインなしで再生できます。

### ADB で（パソコンから）

[Android platform-tools](https://developer.android.com/tools/releases/platform-tools) を入れ、USB デバッグを有効にして端末を接続した状態で:

```
adb install -r MySpotify-0.4.54-android-arm64.apk
```

パソコンから起動するには:

```
adb shell am start -n dev.margbug.vinyl/dev.mygo.MyGoActivity
```

同じ `adb install -r` で、設定、ローカル音楽のフォルダー、ログイン状態を保ったままアプリを更新できます。

## APK に入っているもの

- **アプリ内でのネイティブ再生。** Media3/ExoPlayer と Widevine（システムの `MediaDrm` 経由）を使用し、ブラウザーもポップアップウインドウも開きません。再生中はフォアグラウンドサービスがバックグラウンドや画面オフでも再生を維持します。一時停止中や再生していないときはサービスが止まり通知も消えるので、Android は他のアプリと同じようにこのアプリを終了できます。
- **通知とロック画面の操作。** カバーアート、曲名、アーティスト、進行状況、前へ / 再生・一時停止 / 次へ、再生モードに対応。ヘッドホンやメディアキーも使えます。
- **再生モード。** リニア（リスト順）、シャッフル、すべてリピート（キュー全体）、1 曲リピート（現在の曲）を「再生中」画面の 1 つのチップで切り替えられます。
- **スマートフォンのフォルダーからのローカル音楽。** Android のファイルピッカー（Storage Access Framework）でフォルダーを選びます。サブフォルダーも読み込み、長さを表示し、「アーティスト - タイトル」形式の名前を分け、「(128 kbps)」のようなビットレート表記を除きます。ファイルはコピーせずその場で再生します。MP3、FLAC、M4A、AAC、OGG、Opus、WAV、WMA、MKA、MP4 に対応。ローカル音楽にはログイン不要です。
- **6 つのインターフェース言語とシステム。** Español（既定）、English、Italiano、日本語、简体中文、繁體中文。日付、複数形、スペイン語風の短縮数値、Spotify の見出しは選んだ言語に従います。設定 › 外観 › 言語 でいつでも変更できます。
- **プレーヤーと各ページ**：ホーム、デイリーミックス、チャート、検索、プレイリスト、アルバム、アーティスト、LRCLIB と NetEase の歌詞（翻訳付き）、MV、ポッドキャスト、キュー、ラジオ、最近再生した項目。
- **スマートフォン向けレイアウト**：コンパクトなサイドバー、2 列のショートカット、積み重ねたヘッダー、丸みのあるフローティング再生バー、タブと動く歌詞付きの「再生中」画面、アダプティブアイコン。
- **分析も追跡もなし。** 設定、ログイン状態、選んだ音楽フォルダーは端末の中に残ります。

## ソースコード

このビルドのソースコードはすべてこのリポジトリにあります:

| パス | 内容 |
|---|---|
| `internal/player/androidaudio/` | Android オーディオエンジン: `AudioPlayerPlugin.kt`（ExoPlayer + Widevine）、`AudioControls.kt`（MediaSession、メタデータ、状態）、`PlaybackService.kt`（フォアグラウンドサービスと MediaStyle 通知）、`LocalMusic.kt`（SAF のフォルダー選択と一覧）、Go バインディングの `androidaudio.go` |
| `internal/app/` | 画面とページ。`ui_local.go`（ローカル音楽）、`ui_mode.go`（再生モード）、`language.go`（スペイン語の選択肢と書式） |
| `internal/l10n/es.json` | スペイン語カタログ（他の 5 言語が隣にあります） |
| `third_party/mygo/` | `go.mod` の `replace` で使っている [MyGo](https://github.com/egoist/mygo) のフォーク |

APK をビルドする（Go 1.27.3 以降、JDK 17、Android SDK）:

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

APK は `build.noindex/android/vinyl-0.4.54.apk` に出力されます（配布するなら `MySpotify-0.4.54-android-arm64.apk` に名前を変えてください）。テスト: `go test ./internal/...`。英語のガイドは [README.md](README.md)、スペイン語のガイドは [README.es.md](README.es.md) にあります。

## 注記と免責事項

- MySpotify は個人のプロジェクトです。Spotify とは関係がなく、Spotify の承認も受けていません。
- 公開 API ではなく Spotify のウェブプレーヤーの内部インターフェースを使っているので、Spotify がいつ変更してもおかしくありません。この使い方は Spotify の利用規約に反する可能性が高く、アカウントが制限されるおそれがあります。自分のアカウントだけを使い、自己責任で利用してください。
- Spotify のカタログを再生するには Spotify アカウントが必要です。APK はデバッグ鍵で署名されており、Google Play ではなく手動インストール向けです。
- ローカル音楽は Spotify なしで再生でき続けます。ネットワークが必要なのは Spotify のカタログ、歌詞、動画だけです。

## クレジットとライセンス

- 元のプロジェクト: [margbug01/MySpotify](https://github.com/margbug01/MySpotify)。
- [MyGo](https://github.com/egoist/mygo)（Go 向けのネイティブ UI フレームワーク）、Android の再生には [Media3 / ExoPlayer](https://github.com/androidx/media)。
- 歌詞は [LRCLIB](https://lrclib.net/) と NetEase Cloud Music から。[hls.js](https://github.com/video-dev/hls.js)（Apache-2.0）を `internal/player/web/hls.min.js` に同梱。
- スペイン語翻訳と Android 版はこのリポジトリで追加しました。

ライセンスは元のプロジェクトに従い [AGPL-3.0](LICENSE)。Spotify は Spotify AB の商標です。MySpotify という名前は何を再生するかを示すだけで、Spotify との関係はありません。
