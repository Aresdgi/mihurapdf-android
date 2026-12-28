# Desarrollo en Android

## Compilar

Usa JDK 17, Android SDK Platform 35 y Build Tools 35.0.0. Abre la raíz del proyecto en Android Studio o define `ANDROID_HOME` con la ruta del SDK.

En Linux y macOS, ejecuta desde la raíz el siguiente comando.

```sh
./gradlew assembleDebug
```

En Windows, usa `gradlew.bat assembleDebug`. La primera compilación descarga Gradle y las dependencias. El resultado queda en `app/build/outputs/apk/debug/app-debug.apk`.

La compilación local usa la clave de depuración de Android. Si ya instalaste la APK de distribución, desinstálala antes de instalar una compilación con otra firma.

## Pruebas

```sh
./gradlew testDebugUnitTest lintDebug
./gradlew connectedDebugAndroidTest
```

El segundo comando requiere un emulador o un dispositivo de pruebas con Android 8.0 o posterior. Las pruebas de interfaz cubren la navegación por la guía, el índice, el zoom, el botón «Abrir» y la vuelta al documento.

## Estructura

| Paquete | Responsabilidad |
| --- | --- |
| [pdf](../app/src/main/java/dev/mihura/preview/pdf) | Acceso en modo de lectura, tamaño de las imágenes y renderizado fuera del hilo principal |
| [reader](../app/src/main/java/dev/mihura/preview/reader) | Estado del documento, navegación, gestos y zoom |
| [ui](../app/src/main/java/dev/mihura/preview/ui) | Controles y símbolos del visor |
| [edition](../app/src/main/java/dev/mihura/preview/edition) | Presentación de la edición y reproducción de audio en primer plano |

Los PDF incluidos ya están en [assets](../app/src/main/assets). Si vas a modificar su diseño, instala ReportLab, las fuentes Liberation Sans, Serif y Mono y la utilidad `fc-match`. Ejecuta `python3 tools/guide.py` para regenerarlos.

## Límites de esta versión

El lector procesa una página cada vez, con un máximo de cuatro millones de píxeles por imagen. Además de los PDF incluidos en la APK, abre PDF del dispositivo con el botón «Abrir» (selector de archivos del sistema) y se ofrece como destino en «Abrir con» de otras aplicaciones. Recuerda el último documento abierto desde el selector y la página por la que iba. Los PDF protegidos con contraseña no se pueden abrir: `PdfRenderer` no admite contraseña y la aplicación muestra un aviso.

Puedes comprobar la descarga desde el directorio raíz en Linux.

```sh
(cd downloads && sha256sum -c SHA256SUMS)
```
