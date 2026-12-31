# MySpotify — edición en español

**Cliente de Spotify para Windows, macOS y Android**, con la interfaz en español, reproductor nativo y música local.

Spotify convertido en una aplicación de verdad: interfaz nativa, letra que se desplaza, vídeos musicales y pódcast en vídeo. Las cuentas gratuitas reproducen canciones completas y puedes explorar la aplicación antes de iniciar sesión.

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md) · [Italiano](README.it.md) · **Español**

## Novedades de esta edición

- **Interfaz en español**: más de 580 textos traducidos, incluidos los controles y diálogos nativos de MyGo.
- **Español por defecto**: las instalaciones nuevas y las que seguían el idioma del sistema arrancan en español. Puedes cambiarlo en **Configuración › Apariencia › Idioma** entre Sistema, 简体中文, 繁體中文, English, Español, Italiano y 日本語.
- **Formato español**: fechas abreviadas (`10 nov`), saludos, números compactos (`12 mil`) y plurales (`1 canción`, `2 canciones`).
- **Títulos de Spotify en español**: las peticiones envían `Accept-Language: es`, de modo que Spotify devuelve sus secciones y listas oficiales en español. «Canciones que te gustan» también aparece en español.
- **Idioma del sistema no disponible**: si eliges «Sistema» y tu idioma no está entre los disponibles, la aplicación muestra español en lugar de chino.
- **Cierre corregido**: pulsar el botón de cerrar (X) ahora cierra la aplicación de verdad. Si prefieres que siga en segundo plano, desactiva «Salir al cerrar la ventana» en Configuración › Ventana. Las configuraciones antiguas se migran automáticamente.
- **Documentación**: este README y el `README.txt` que acompaña al ejecutable están en español.
- **Edición Android**: reproductor nativo en la app (Media3/ExoPlayer + Widevine), sin abrir el navegador ni ventanas emergentes; controles en la notificación y en la pantalla de bloqueo; música local desde una carpeta del teléfono; modos de reproducción; barra flotante y pantalla «Reproduciendo» adaptadas al móvil.

## Edición Android

APK para teléfonos y tablets Android **arm64** (Android 8 o posterior), firmado en modo depuración para instalar por tu cuenta.

| | |
|---|---|
| **Reproductor nativo** | La música suena dentro de la app con Media3/ExoPlayer y Widevine del sistema: no se abre Chrome ni ninguna ventana emergente. Sigue sonando en segundo plano y con la pantalla apagada. |
| **Notificación y pantalla de bloqueo** | Portada, título, artista, barra de progreso y controles de anterior, reproducir/pausa, siguiente y modo de reproducción. También responde a auriculares y teclas multimedia. |
| **Música local** | Elige una carpeta del teléfono (selector SAF de Android; solo se pide permiso de lectura y no se copia nada). Lee subcarpetas, muestra duración, separa «Artista - Título» y quita sufijos como «(128 kbps)». No hace falta iniciar sesión para escucharla. |
| **Modos de reproducción** | Lineal, Aleatorio, Repetir todo y Repetir una canción, con un chip en «Reproduciendo» y «Escenario»: un toque pasa al siguiente modo. |
| **Interfaz de móvil** | Barra lateral compacta, accesos en dos columnas, encabezados apilados, ajustes adaptados, barra flotante redondeada del reproductor e icono adaptativo. |
| **Ajustes y datos** | Los ajustes se guardan en el almacenamiento privado de la app; la sesión de Spotify se conserva entre arranques. |

### Instalar el APK

1. Descarga [`MySpotify-0.4.54-android-arm64.apk`](MySpotify-0.4.54-android-arm64.apk).
2. Ábrelo en el móvil y permite «Instalar aplicaciones desconocidas» para el explorador de archivos si te lo pide.
3. O instálalo por ADB desde un ordenador:

   ```
   adb install -r MySpotify-0.4.54-android-arm64.apk
   ```

   El paquete es `dev.margbug.vinyl`; la actividad de inicio, `dev.margbug.vinyl/dev.mygo.MyGoActivity`.

Las actualizaciones se instalan encima con `adb install -r` (o abriendo el APK nuevo): los ajustes, la carpeta de música local y la sesión se conservan.

## Por qué MySpotify

| | |
|---|---|
| **Parece software de escritorio** | La interfaz la dibuja [MyGo](https://github.com/egoist/mygo) de forma nativa, no es una página web en un marco: barra lateral, barra del reproductor, pantalla completa de Reproduciendo, escenario de ritmo, teclas multimedia del sistema, atajos globales y temas claro y oscuro. Al cerrar la ventana la música sigue sonando desde la bandeja del sistema. |
| **Explora sin iniciar sesión** | La búsqueda, la página de inicio, las listas, los álbumes y los artistas están disponibles nada más abrir. Inicia sesión cuando quieras escuchar. |
| **Canciones completas con cuenta gratuita** | Inicias sesión en la propia página de Spotify. El módulo DRM del componente web del sistema descifra el audio, igual que al escuchar en el navegador, a 128k AAC. |
| **Letra para casi todo** | Lo que falta en Spotify se obtiene de NetEase Cloud Music y LRCLIB. Las letras sincronizadas tienen prioridad y se exige que el título y la duración coincidan. Activa **Mostrar letra en escritorio** en **Configuración › Letra en escritorio** para ver flotando la línea actual sobre todas las ventanas. |
| **Vídeos musicales** | Las canciones con vídeo llevan una pequeña etiqueta «MV»: haz clic para reproducirlo o cámbialo desde la barra del reproductor y Reproduciendo. |
| **Pódcast para oír, ver y leer** | Los pódcast en vídeo muestran su imagen con un clic. La transcripción se desplaza como la letra y se ilumina palabra a palabra; haz clic en una frase para saltar a ella. |
| **Casi todo lo que tiene Spotify** | Inicio, mezclas diarias, éxitos, categorías, listas, álbumes, artistas, canciones, tu perfil, búsqueda, «Me gusta», seguimiento, guardados, edición de tus listas, reproducir a continuación, cola, radio y escuchado recientemente. |
| **Tus datos se quedan en tu equipo** | Sin analítica ni rastreo. Solo se conecta a Spotify, Gravatar, NetEase y LRCLIB para letras, Shazam al reconocer una canción y GitHub para comprobar actualizaciones. |

## Primeros pasos (Windows)

1. Descarga `MySpotify-0.4.54-windows-amd64-es.zip`, descomprímelo en cualquier carpeta y ejecuta `MySpotify.exe`.
2. La aplicación no está firmada, así que la primera vez Windows puede mostrar «Windows protegió tu PC»: pulsa **Más información › Ejecutar de todas formas**.
3. Requiere Windows 10 u 11 x64 y el entorno de ejecución [WebView2](https://developer.microsoft.com/microsoft-edge/webview2/) (incluido en Windows 11 y presente en la mayoría de equipos con Windows 10).

## Iniciar sesión

Haz clic en **Iniciar sesión** e inicia sesión en la página de Spotify que se abre. La sesión se guarda en tu equipo cifrada, así que no tendrás que repetirla cada vez.

## Atajos de teclado

| Acción | Teclas (⌘ en lugar de Ctrl en macOS) |
| --- | --- |
| Reproducir / pausar | `Espacio` |
| Anterior / siguiente | `Ctrl+←` / `Ctrl+→` |
| Me gusta de la canción actual | `Ctrl+D` |
| Abrir Reproduciendo | `Ctrl+L` |
| Buscar | `Ctrl+F` |
| Nueva lista | `Ctrl+N` |
| Configuración | `Ctrl+,` |
| Ampliar / reducir zoom | `Ctrl+=` / `Ctrl+-` |
| Zoom según el tamaño de texto del sistema | `Ctrl+0` |
| Atrás / adelante | Botones laterales del ratón |
| Vídeo: pantalla completa / salir | `F` / `Esc` |
| Vídeo: letra 0,5 s antes / después | `[` / `]` |

En **Configuración › Atajos globales** puedes asignar una combinación a reproducir/pausar, siguiente y anterior para usarla desde cualquier aplicación.

## Dónde se guardan los ajustes y la sesión

| Qué | Windows | macOS |
| --- | --- | --- |
| Ajustes, posición de reproducción, historial local, registro | `%APPDATA%\Vinyl` | `~/Library/Application Support/Vinyl` |
| Inicio de sesión | `%LOCALAPPDATA%\Vinyl\WebView2` | `~/Library/WebKit/dev.margbug.vinyl` |
| Cookies para renovar la sesión (cifradas) | `%LOCALAPPDATA%\Vinyl\account-cookies` | `~/Library/Application Support/Vinyl/account-cookies` |

Las cookies se cifran con DPAPI ligado al usuario actual en Windows y con una clave del llavero en macOS. Se borran al cerrar sesión o cuando caduca.

## Compilar desde el código fuente

Se necesita Go 1.27.3 o posterior y no hace falta cgo.

```
go test ./...
CGO_ENABLED=0 go build -trimpath -ldflags="-H windowsgui -s -w" -o outputs/MySpotify.exe .
```

El APK de Android se compila con la herramienta `mygo` (ya declarada en `go.mod`), JDK 17 y el SDK de Android. El fork de MyGo vive en `third_party/mygo` y se usa mediante `replace` en `go.mod`:

```
set ANDROID_HOME=C:\Android
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot
go tool mygo build -platform android/arm64
```

El APK queda en `build.noindex/android/vinyl-0.4.54.apk` (renómbralo a `MySpotify-0.4.54-android-arm64.apk` si quieres distribuir esa copia).

La guía de desarrollo completa está en [DEVELOPMENT.en.md](DEVELOPMENT.en.md).

## Créditos y licencia

- La interfaz procede de [egoist/mygo-cloudmusic](https://github.com/egoist/mygo-cloudmusic), con datos y reproducción de Spotify.
- [MyGo](https://github.com/egoist/mygo), un marco de interfaz nativo para Go.
- [hls.js](https://github.com/video-dev/hls.js) (Apache-2.0) en `internal/player/web/hls.min.js`.
- Letras de [LRCLIB](https://lrclib.net/) y NetEase Cloud Music.
- Traducción al español añadida en esta edición.

Licencia [AGPL-3.0](LICENSE), siguiendo el proyecto original. Spotify es una marca registrada de Spotify AB; el nombre MySpotify solo indica qué reproduce y no implica relación con Spotify. Proyecto original: <https://github.com/margbug01/MySpotify>.
