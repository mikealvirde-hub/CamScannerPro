# CamScanner Pro — Creador: Mike 🐻

Aplicación Android nativa (Capacitor + Kotlin) con modo oscuro sin animaciones, logo vectorizado de la C turquesa con oso centrado, escáner individual, lote múltiple con generación de PDF multipágina, flujo guiado de Documentos ID (Anverso + Reverso en hoja A4), libro A|B, fotos ID, firma manuscrita, puente a tu app de cámara de 13 MP e inicio de sesión con Google Drive mediante redirección nativa al navegador.

## Archivos planos incluidos
1. `index.html` — Interfaz completa y lógica en Canvas + generador PDF real (`pdf-lib`).
2. `package.json` — Dependencias de Capacitor.
3. `capacitor.config.json` — Configuración del paquete `com.mike.camscannerpro`.
4. `HybridBridgePlugin.kt` — Puente nativo en Kotlin para Cámara Pro (13 MP) y redirección OAuth de Google Drive (`com.mike.camscannerpro:/oauth2redirect`).
5. `MainActivity.kt` — Actividad principal que registra `HybridBridgePlugin`.
6. `file_paths.xml` — Configuración de `FileProvider` de Android.
7. `app_icon.svg` — Ícono vectorizado limpio de la app.
