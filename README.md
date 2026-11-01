<p align="center"><img src="logo/logo-wide.png" alt="Tito Trompeta vs los Minipiratas" width="720"></p>

# Tito Trompeta vs los Minipiratas

Juego 3D de acción para el móvil, en horizontal. Eres un trompetista aventurero que acaba con minipiratas a base de notas musicales, con mejoras locas para la trompeta, poderes, jefes cada 3 niveles y niveles infinitos.

## Descargar la APK

Cada vez que se sube algo a `main`, GitHub Actions compila la APK sola:

- **Releases → "Tito Trompeta (última versión)" → `TitoTrompeta.apk`**
- O en la pestaña **Actions**, dentro de la última ejecución, en *Artifacts*.

Para instalarla en Android, abre el archivo y permite instalar apps de origen desconocido cuando te lo pida.

## Actualizaciones (igual que StreakNote)

La app comprueba al abrirse, y cada 15 minutos al volver a ella, un `version.json` que está en Google Drive:

```json
{ "latest": 3, "latest_name": "2.1", "min": 1, "apk_url": "enlace de Drive del APK" }
```

- `latest` mayor que la versión instalada (`versionCode`): sale un **aviso de versión nueva** con botón de descarga.
- `min` mayor que la versión instalada: sale una **pantalla obligatoria** que bloquea el juego hasta actualizar.
- Cambios pequeños: subversión (2.1.1). Salto de número solo con funciones nuevas.

**Publicar una versión nueva:**
1. Sube `versionCode` (+1) y `versionName` en `android/app/build.gradle` y haz push. GitHub compila la APK.
2. Baja `TitoTrompeta.apk` de *Releases* y súbela a Drive encima de la anterior (*Administrar versiones*), para que el enlace no cambie.
3. Edita el `version.json` de Drive (también con *Administrar versiones*): pon `latest` y `latest_name` nuevos y, si quieres forzarla, sube `min`.

El enlace del `version.json` va en `VERSION_URL`, dentro de `android/app/build.gradle`. Tiene que ser de descarga directa y público:
`https://drive.google.com/uc?export=download&id=ID_DEL_ARCHIVO`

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
