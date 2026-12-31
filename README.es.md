<div align="center">

<img src="assets/icon.png" width="104" alt="MySpotify">

# MySpotify — APK para Android

**Un reproductor nativo de Spotify para Android, con la interfaz en español, inglés, italiano, japonés, chino simplificado y chino tradicional.**

[English](README.md) · **Español** · [Italiano](README.it.md) · [日本語](README.ja.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[![Descargar el APK](https://img.shields.io/badge/Descargar-APK%20%C2%B7%2022%2C6%20MB-ef3b45?style=for-the-badge)](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3a6ea5?style=flat-square)](#requisitos)
[![arm64](https://img.shields.io/badge/CPU-arm64--v8a-555555?style=flat-square)](#requisitos)
[![AGPL-3.0](https://img.shields.io/badge/Licencia-AGPL--3.0-c2410c?style=flat-square)](LICENSE)

**[⬇ Descargar el APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)** · [Instalar](#instalar) · [Read in English](README.md) · [Código fuente](#código-fuente)

</div>

Este repositorio publica **MySpotify como APK para Android**. Es el mismo reproductor Go + MyGo que la aplicación de escritorio, funcionando de forma nativa en el móvil con un motor de audio dentro de la propia app (Media3/ExoPlayer + Widevine mediante el `MediaDrm` del sistema). La música suena dentro de la aplicación: no se abre ningún navegador, ni WebView, ni ventana emergente para reproducir una canción.

## Descargar

| Archivo | Tamaño | Versión |
|---|---|---|
| [`MySpotify-0.4.54-android-arm64.apk`](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk) | 22,6 MB | 0.4.54 |

<a id="requisitos"></a>

| | |
|---|---|
| Paquete | `dev.margbug.vinyl` |
| Versión | 0.4.54 (versionCode 454) |
| CPU | arm64-v8a (móviles y tablets de 64 bits) |
| Android mínimo | 8.0 Oreo (API 26) |
| Firma | Clave de depuración, para instalar por tu cuenta (no sirve para Google Play) |
| Idiomas de la interfaz | Sistema (sigue el idioma del móvil), Español, English, 简体中文, 繁體中文, Italiano, 日本語 — español por defecto (Configuración › Apariencia › Idioma) |

## Instalar

### En el móvil (recomendado)

1. Abre esta página en el móvil y pulsa **[Descargar el APK](https://github.com/MrNantadet/MySpotify/raw/refs/heads/main/MySpotify-0.4.54-android-arm64.apk)**, o copia el archivo al teléfono por USB.
2. Abre el archivo descargado: tócalo en la notificación o en la aplicación **Archivos**.
3. Si Android lo pide, permite **Instalar aplicaciones desconocidas** para el navegador o el explorador de archivos desde el que instalas y pulsa **Instalar**.
4. Si la instalación se rechaza por un conflicto de firma (hay otra versión con el mismo paquete instalada, como la app oficial de MySpotify), desinstálala primero; perderás sus ajustes.
5. Abre **MySpotify**. Puedes explorar sin cuenta; inicia sesión en Spotify cuando quieras escuchar su catálogo. La música local funciona sin iniciar sesión.

### Por ADB (desde un ordenador)

Con [Android platform-tools](https://developer.android.com/tools/releases/platform-tools), la depuración USB activada y el móvil conectado:

```
adb install -r MySpotify-0.4.54-android-arm64.apk
```

Para abrirla desde el ordenador:

```
adb shell am start -n dev.margbug.vinyl/dev.mygo.MyGoActivity
```

El mismo `adb install -r` actualiza la app conservando los ajustes, el permiso de música local y la sesión.

## Qué incluye el APK

- **Reproductor nativo, dentro de la app.** Media3/ExoPlayer con Widevine (a través del `MediaDrm` del sistema): sin navegador y sin ventanas emergentes. Mientras suena música, un servicio en primer plano la mantiene en segundo plano y con la pantalla apagada; al pausar o si no se reproduce, el servicio se detiene y la notificación desaparece, así Android puede cerrar la app como cualquier otra.
- **Controles en la notificación y en la pantalla de bloqueo.** Portada, título, artista, progreso, anterior / reproducir-pausa / siguiente y modo de reproducción; también responden los auriculares y las teclas multimedia.
- **Modos de reproducción.** Lineal (orden de la lista), Aleatorio, Repetir todo (toda la cola) y Repetir una canción (la canción actual), en un solo chip dentro de «Reproduciendo».
- **Música local del teléfono.** Permite el acceso a música y audio y la app lista toda la música guardada en el dispositivo, esté donde esté (también en carpetas que el selector de Android no deja elegir); muestra la duración, separa nombres «Artista - Título» y quita sufijos como «(128 kbps)». Los archivos se reproducen donde están, sin copiarlos: MP3, FLAC, M4A, AAC, OGG, Opus, WAV, WMA, MKA y MP4. No hace falta iniciar sesión.
- **Seis idiomas de interfaz más Sistema.** Español (por defecto), English, Italiano, 日本語, 简体中文 y 繁體中文. Las fechas, los plurales, los números compactos al estilo español y los títulos de Spotify siguen el idioma elegido; se cambia en Configuración › Apariencia › Idioma.
- **El reproductor y sus páginas**: inicio, mezclas diarias, éxitos, búsqueda, listas, álbumes, artistas, letra de LRCLIB y NetEase con traducción, vídeos musicales, pódcast, cola, radio y escuchado recientemente.
- **Interfaz de móvil**: barra lateral compacta, accesos en dos columnas, encabezados apilados, barra flotante redondeada del reproductor, «Reproduciendo» con pestañas y letra animada, icono adaptativo.
- **Sin analíticas ni rastreo.** Los ajustes, la sesión y el permiso de música local se quedan en el teléfono.

## Código fuente

El código completo de esta compilación está en este repositorio:

| Ruta | Qué es |
|---|---|
| `internal/player/androidaudio/` | Motor de audio de Android: `AudioPlayerPlugin.kt` (ExoPlayer + Widevine), `AudioControls.kt` (MediaSession, metadatos y estado), `PlaybackService.kt` (servicio en primer plano y notificación MediaStyle), `LocalMusic.kt` (permiso de audio y listado con MediaStore), y los enlaces Go `androidaudio.go` |
| `internal/app/` | Interfaz y páginas; `ui_local.go` (música local), `ui_mode.go` (modos de reproducción), `language.go` (opción de español y formatos) |
| `internal/l10n/es.json` | Catálogo en español (junto a los otros cinco idiomas) |
| `third_party/mygo/` | Fork de [MyGo](https://github.com/egoist/mygo) usado mediante la directiva `replace` de `go.mod` |

Compilar el APK (Go 1.27.3 o posterior, JDK 17 y el SDK de Android):

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

El APK queda en `build.noindex/android/vinyl-0.4.54.apk` (renómbralo a `MySpotify-0.4.54-android-arm64.apk` si quieres distribuir esa copia). Tests: `go test ./internal/...`. La guía en inglés está en [README.md](README.md). El proyecto también compila la edición de escritorio (Windows y macOS) a partir del mismo código Go/MyGo; la documentación original de escritorio está en [margbug01/MySpotify](https://github.com/margbug01/MySpotify).

## Notas y descargo de responsabilidad

- MySpotify es un proyecto personal. No tiene relación con Spotify ni está respaldado por Spotify.
- Usa las interfaces internas del reproductor web de Spotify en lugar de una API pública, y Spotify puede cambiarlas en cualquier momento. Usarlo así probablemente vaya contra sus términos de uso y podría hacer que restrinjan tu cuenta. Úsalo solo con tu propia cuenta y bajo tu responsabilidad.
- Para reproducir el catálogo de Spotify hace falta una cuenta de Spotify; el APK está firmado con una clave de depuración y está pensado para instalarlo por tu cuenta, no para Google Play.
- La música local funciona sin Spotify; solo el catálogo de Spotify, las letras y los vídeos necesitan conexión.

## Créditos y licencia

- Proyecto original: [margbug01/MySpotify](https://github.com/margbug01/MySpotify).
- [MyGo](https://github.com/egoist/mygo), framework de interfaz nativa para Go; [Media3 / ExoPlayer](https://github.com/androidx/media) para la reproducción en Android.
- Letras de [LRCLIB](https://lrclib.net/) y NetEase Cloud Music; [hls.js](https://github.com/video-dev/hls.js) (Apache-2.0) en `internal/player/web/hls.min.js`.
- Traducción al español y edición Android añadidas en este repositorio.

Licencia [AGPL-3.0](LICENSE), siguiendo el proyecto original. Spotify es una marca registrada de Spotify AB; el nombre MySpotify solo indica qué reproduce y no implica relación con Spotify.
