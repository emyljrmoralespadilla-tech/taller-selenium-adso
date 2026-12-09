# Taller de Recuperación - Automatización de Pruebas y Reportes de Evidencias (ADSO)

**Aprendiz:** Emyl Junior Morales Padilla  
**Programa:** Tecnólogo en Análisis y Desarrollo de Software (ADSO) - SENA  
**Stack técnico:** Java 21 (LTS), Maven, Selenium WebDriver 4.27.0, ExtentReports 5.1.2

## Estructura de Entregables

1. **`Ejercicio1EvidenciasEtapas.java`**  
   Captura de pantalla por etapas del flujo de catálogo, detalle y carrito en Demoblaze.
    - Evidencias: `evidencias_consulta/` (`01_catalogo.png`, `02_detalle.png`, `03_carrito.png`).

2. **`Ejercicio2CapturaComponente.java`**  
   Captura puntual de componentes web (`WebElement`) en Automation Exercise.
    - Evidencias: `capturas_componentes/` (`tarjeta_producto.png`, `campo_busqueda.png`).

3. **`Ejercicio3EvidenciasCondicionales.java`**  
   Captura condicional de evidencias según el resultado de validación de login en The Internet Herokuapp.
    - Evidencias: `evidencias_condicionales/` (`error_login_invalido.png`, `login_exitoso.png`).

4. **`Ejercicio4ReporteExtent.java`**  
   Generación de reporte HTML de evidencias con ExtentReports (`ExtentSparkReporter`).
    - Reporte: `reporte_extent_ej4/reporte_evidencias.html`.

5. **`TallerIntegradorExtent.java`**  
   Ejecución integradora multi-escenario (catálogo, captura de componente y validación condicional de acceso) con reporte consolidado.
    - Reporte: `reporte_integrador_adso/reporte_integrador.html`.

## Instrucciones de Ejecución

1. Abrir el proyecto Maven en IntelliJ IDEA con **JDK 21**.
2. Sincronizar dependencias de Maven (`pom.xml`).
3. Ejecutar el método `main` de cada clase desde `src/main/java/`.
4. Para visualizar los reportes HTML con sus capturas embebidas, abrir los archivos `.html` manteniendo su carpeta de imágenes contigua.