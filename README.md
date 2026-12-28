<p align="center">
  <img src="assets/icon.svg" width="88" height="88" alt="">
</p>
<h1 align="center">MihuraPDF</h1>
<p align="center">Preview del mejor lector de PDF para Android.</p>

<p align="center">
  <strong><a href="https://github.com/XMihura/MihuraPDF-Android/releases/download/v0.1.6/MihuraPDF-0.1.6.apk">Descargar la APK para Android</a></strong><br>
  <sub>v0.1.6 · 1,6 MB · Android 8.0 o posterior · <a href="downloads/SHA256SUMS">SHA-256</a></sub>
</p>

## Instalación

1. Desde el móvil o la tableta, descarga [MihuraPDF-0.1.6.apk](https://github.com/XMihura/MihuraPDF-Android/releases/download/v0.1.6/MihuraPDF-0.1.6.apk).
2. Toca el archivo en **Descargas** y elige **Instalar**.
3. Pulsa **Abrir**. Se cargará *Primeros pasos*, una guía de cuatro páginas. Desliza hacia la izquierda para empezar.

Si Android pide permiso para instalar desde tu navegador o gestor de archivos, concédelo solo si confías en la descarga. Puedes retirarlo después en Ajustes.

<p align="center">
  <img src="docs/screenshots/portada.png" width="30%" alt="Portada de la guía de lectura">
  &nbsp;
  <img src="docs/screenshots/gestos.png" width="30%" alt="Gestos para pasar página, ampliar y mover el papel">
  &nbsp;
  <img src="docs/screenshots/detalle.png" width="30%" alt="Prueba de lectura con cinco tamaños de letra">
</p>

## Lectura

- **Abrir** te deja elegir un PDF de tu dispositivo. También puedes abrirlo desde otra aplicación con «Abrir con» y MihuraPDF recuerda el último documento y la página.
- **Índice** te lleva a cada sección de la guía.
- **Desliza** con la página completa o usa las flechas. Toca el número de página para saltar a otra.
- **Toca dos veces** para ampliar una zona. Arrastra para recorrerla y vuelve a tocar dos veces para ver la página entera.
- **Pellizca** para ajustar el zoom. Toca el porcentaje para volver al tamaño inicial.

Esta versión de prueba incluye los documentos de muestra y abre los PDF que elijas de tu dispositivo. No necesita cuenta ni conexión a Internet. Los PDF protegidos con contraseña no se pueden abrir.

## Desarrollo

Kotlin, Jetpack Compose y `PdfRenderer` de Android. El proyecto incluye el wrapper de Gradle y los documentos de muestra.

[Compilar y ejecutar las pruebas](docs/desarrollo.md)
