<div align="center">

<img src="assets/icon.png" width="104" alt="MySpotify">

# MySpotify — APK per Android

**Un lettore Spotify nativo per Android, con l'interfaccia in spagnolo, inglese, italiano, giapponese, cinese semplificato e cinese tradizionale.**

[English](README.md) · [Español](README.es.md) · **Italiano** · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[![Scarica l'APK](https://img.shields.io/badge/Scarica-APK%20%C2%B7%2022%2C6%20MB-ef3b45?style=for-the-badge)](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3a6ea5?style=flat-square)](#requisiti)
[![arm64](https://img.shields.io/badge/CPU-arm64--v8a-555555?style=flat-square)](#requisiti)
[![AGPL-3.0](https://img.shields.io/badge/Licenza-AGPL--3.0-c2410c?style=flat-square)](LICENSE)

**[⬇ Scarica l'APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** · [Installazione](#installazione) · [Read in English](README.md) · [Codice sorgente](#codice-sorgente)

</div>

Questo repository pubblica **MySpotify come APK per Android**. È lo stesso lettore Go + MyGo dell'app desktop, in esecuzione nativa sul telefono con un motore audio interno all'app (Media3/ExoPlayer + Widevine tramite il `MediaDrm` di sistema). La musica suona dentro l'app: non si apre nessun browser, nessuna WebView e nessuna finestra pop-up per riprodurre un brano.

## Download

| File | Dimensione | Versione |
|---|---|---|
| [`MySpotify-0.4.54-android-arm64.apk`](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk) | 22,6 MB | 0.4.54 |

<a id="requisiti"></a>

| | |
|---|---|
| Pacchetto | `dev.margbug.vinyl` |
| Versione | 0.4.54 (versionCode 454) |
| CPU | arm64-v8a (telefoni e tablet a 64 bit) |
| Android minimo | 8.0 Oreo (API 26) |
| Firma | Chiave di debug, per l'installazione manuale (non per Google Play) |
| Lingue dell'interfaccia | Sistema (segue il telefono), Español, English, 简体中文, 繁體中文, Italiano, 日本語 — spagnolo per impostazione predefinita (Impostazioni › Aspetto › Lingua) |

## Installazione

### Sul telefono (consigliato)

1. Apri questa pagina sul telefono e tocca **[Scarica l'APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)**, oppure copia il file sul telefono via USB.
2. Apri il file scaricato: toccalo nella notifica o nell'app **File**.
3. Se Android lo chiede, consenti **Installa app sconosciute** per il browser o il file manager da cui stai installando, poi tocca **Installa**.
4. Se l'installazione viene rifiutata per un conflitto di firma (c'è un'altra versione con lo stesso pacchetto installata, come la MySpotify ufficiale), disinstalla prima quella; perderai le sue impostazioni.
5. Apri **MySpotify**. Puoi esplorare senza account; accedi a Spotify quando vuoi riprodurre il catalogo Spotify. La musica locale funziona senza accedere.

### Con ADB (da un computer)

Con [Android platform-tools](https://developer.android.com/tools/releases/platform-tools), il debug USB attivo e il telefono collegato:

```
adb install -r MySpotify-0.4.54-android-arm64.apk
```

Per avviarla dal computer:

```
adb shell am start -n dev.margbug.vinyl/dev.mygo.MyGoActivity
```

Lo stesso `adb install -r` aggiorna l'app sul posto, mantenendo impostazioni, il permesso per la musica locale e la sessione.

## Cosa c'è nell'APK

- **Riproduzione nativa, nell'app.** Media3/ExoPlayer con Widevine (tramite il `MediaDrm` di sistema): nessun browser e nessuna finestra pop-up. Un servizio in primo piano mantiene la musica in riproduzione in background e con lo schermo spento; in pausa o senza riproduzione si ferma e la notifica sparisce, così Android può chiudere l'app come qualsiasi altra.
- **Controlli nella notifica e sulla schermata di blocco.** Copertina, titolo, artista, avanzamento, precedente / riproduci-pausa / successivo e modalità di riproduzione; funzionano anche gli auricolari e i tasti multimediali.
- **Modalità di riproduzione.** Lineare (ordine della lista), Casuale (shuffle), Ripeti tutto (l'intera coda) e Ripeti un brano (il brano corrente), in un solo chip dentro «In riproduzione».
- **Musica locale del telefono.** Consenti l'accesso a musica e audio e l'app elenca tutta la musica salvata sul dispositivo, ovunque sia (anche nelle cartelle che il selettore di Android non lascia scegliere); mostra la durata, separa i nomi «Artista - Titolo» e rimuove suffissi come «(128 kbps)». I file si riproducono da dove sono, senza copiarli: MP3, FLAC, M4A, AAC, OGG, Opus, WAV, WMA, MKA e MP4. Per la musica locale non serve accedere.
- **Sei lingue d'interfaccia più Sistema.** Español (predefinito), English, Italiano, 日本語, 简体中文 e 繁體中文. Date, plurali, numeri compatti in stile spagnolo e le intestazioni di Spotify seguono la lingua scelta; si cambia in qualsiasi momento in Impostazioni › Aspetto › Lingua.
- **Il lettore e le sue pagine**: home, mix giornalieri, classifiche, ricerca, playlist, album, artisti, testi da LRCLIB e NetEase con traduzione, video musicali, podcast, coda, radio, ascoltati di recente.
- **Layout da telefono**: barra laterale compatta, scorciatoie su due colonne, intestazioni impilate, barra del lettore flottante arrotondata, «In riproduzione» con schede e testi animati, icona adattiva.
- **Nessuna analisi né tracciamento.** Impostazioni, sessione e permesso per la musica locale restano sul telefono.

## Codice sorgente

Il codice completo di questa build è in questo repository:

| Percorso | Cos'è |
|---|---|
| `internal/player/androidaudio/` | Motore audio Android: `AudioPlayerPlugin.kt` (ExoPlayer + Widevine), `AudioControls.kt` (MediaSession, metadati e stato), `PlaybackService.kt` (servizio in primo piano e notifica MediaStyle), `LocalMusic.kt` (permesso audio ed elenco con MediaStore) e i binding Go `androidaudio.go` |
| `internal/app/` | Interfaccia e pagine; `ui_local.go` (musica locale), `ui_mode.go` (modalità di riproduzione), `language.go` (opzione spagnola e formati) |
| `internal/l10n/es.json` | Catalogo spagnolo (con gli altri cinque lingue accanto) |
| `third_party/mygo/` | Fork di [MyGo](https://github.com/egoist/mygo) usato con la direttiva `replace` in `go.mod` |

Compila l'APK (Go 1.27.3 o successivo, JDK 17 e Android SDK):

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

L'APK viene scritto in `build.noindex/android/vinyl-0.4.54.apk` (rinominalo `MySpotify-0.4.54-android-arm64.apk` per distribuire quella copia). Test: `go test ./internal/...`. La guida in inglese è in [README.md](README.md) e quella in spagnolo in [README.es.md](README.es.md).

## Note ed esclusione di responsabilità

- MySpotify è un progetto personale. Non ha alcun legame con Spotify e non è approvato da Spotify.
- Usa le interfacce interne del web player di Spotify invece di un'API pubblica, e Spotify può cambiarle in qualsiasi momento. Usarlo in questo modo va probabilmente contro i suoi termini d'uso e potrebbe far limitare il tuo account. Usa solo il tuo account, a tuo rischio.
- Per riprodurre il catalogo Spotify serve un account Spotify; l'APK è firmato con una chiave di debug ed è pensato per l'installazione manuale, non per Google Play.
- L'app continua a riprodurre la musica locale senza Spotify; solo il catalogo Spotify, i testi e i video richiedono la rete.

## Crediti e licenza

- Progetto originale: [margbug01/MySpotify](https://github.com/margbug01/MySpotify).
- [MyGo](https://github.com/egoist/mygo), framework di interfaccia nativa per Go; [Media3 / ExoPlayer](https://github.com/androidx/media) per la riproduzione su Android.
- Testi da [LRCLIB](https://lrclib.net/) e NetEase Cloud Music; [hls.js](https://github.com/video-dev/hls.js) (Apache-2.0) in `internal/player/web/hls.min.js`.
- Traduzione spagnola ed edizione Android aggiunte in questo repository.

Licenza [AGPL-3.0](LICENSE), come il progetto originale. Spotify è un marchio di Spotify AB; il nome MySpotify dice solo cosa riproduce e non implica alcun rapporto con Spotify.
