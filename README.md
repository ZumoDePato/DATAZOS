<p align="center"><img src="logo/logo-wide.png" alt="Tito Trompeta vs los Minipiratas" width="720"></p>

# Tito Trompeta vs los Minipiratas

Juego 3D de acción para el móvil, en horizontal. Eres un trompetista aventurero que acaba con minipiratas a base de notas musicales, con mejoras locas para la trompeta, poderes, jefes cada 3 niveles y niveles infinitos.

## Descargar la APK

Cada vez que se sube algo a `main`, GitHub Actions compila la APK sola:

- **Releases → "Tito Trompeta (última versión)" → `TitoTrompeta.apk`**
- O en la pestaña **Actions**, dentro de la última ejecución, en *Artifacts*.

Para instalarla en Android, abre el archivo y permite instalar apps de origen desconocido cuando te lo pida.

## Estructura

| Carpeta | Qué hay |
|---|---|
| `android/` | Proyecto Android (WebView a pantalla completa, horizontal) |
| `android/app/src/main/assets/www/` | El juego (HTML + Three.js r128), funciona sin conexión |
| `logo/` | Logo e icono (SVG y PNG) |
| `.github/workflows/build-apk.yml` | Compilación automática de la APK |

## Compilar en local

```bash
cd android
gradle assembleDebug   # Gradle 8.7, JDK 17, Android SDK 34
```

La APK queda en `android/app/build/outputs/apk/debug/app-debug.apk`.

## Controles

- Joystick en la mitad izquierda para moverte.
- 🎺 Tocar (mantener) · ⚡ Poder · 💨 Esquiva · AUTO para disparar solo.
