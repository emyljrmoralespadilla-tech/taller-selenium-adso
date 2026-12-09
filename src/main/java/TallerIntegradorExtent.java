import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

public class TallerIntegradorExtent {

    public static void main(String[] args) {
        Path carpetaReporte = Paths.get("reporte_integrador_adso");
        Path carpetaCapturas = carpetaReporte.resolve("evidencias");
        Path rutaHtml = carpetaReporte.resolve("reporte_integrador.html");

        ExtentSparkReporter spark = new ExtentSparkReporter(rutaHtml.toString());
        spark.config().setDocumentTitle("Taller Integrador ADSO - Evidencias Selenium");
        spark.config().setReportName("Ejecución Completa con Selenium WebDriver y ExtentReports");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Aprendiz", "Emyl Morales");
        extent.setSystemInfo("Programa", "ADSO - SENA");
        extent.setSystemInfo("Java SDK", "21");
        extent.setSystemInfo("Selenium", "4.27.0");
        extent.setSystemInfo("ExtentReports", "5.1.2");

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            Files.createDirectories(carpetaCapturas);
            driver.manage().window().maximize();

            // --- Escenario 1: Catálogo y selección de producto (Demoblaze) ---
            ExtentTest caso1 = extent.createTest("Escenario 1 - Catálogo y Detalle de Producto");
            driver.get("https://www.demoblaze.com/");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tbodyid")));

            Path capCatalogo = guardarCaptura(driver, carpetaCapturas.resolve("01_catalogo_demoblaze.png"));
            caso1.log(
                    Status.PASS,
                    "Catálogo principal cargado correctamente.",
                    MediaEntityBuilder.createScreenCaptureFromPath(
                            carpetaCapturas.getFileName() + "/" + capCatalogo.getFileName()
                    ).build()
            );

            wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Laptops"))).click();
            WebElement laptop = wait.until(
                    ExpectedConditions.elementToBeClickable(By.linkText("MacBook Pro"))
            );
            laptop.click();

            String titulo = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#tbodyid .name"))
            ).getText();
            Path capDetalle = guardarCaptura(driver, carpetaCapturas.resolve("02_detalle_producto.png"));
            caso1.log(
                    Status.PASS,
                    "Producto abierto en detalle: " + titulo,
                    MediaEntityBuilder.createScreenCaptureFromPath(
                            carpetaCapturas.getFileName() + "/" + capDetalle.getFileName()
                    ).build()
            );

            // --- Escenario 2: Captura de componente en tienda (Automation Exercise) ---
            ExtentTest caso2 = extent.createTest("Escenario 2 - Búsqueda y Evidencia de Componente");
            driver.get("https://automationexercise.com/products");

            WebElement campoBuscar = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("search_product"))
            );
            campoBuscar.clear();
            campoBuscar.sendKeys("Top");
            driver.findElement(By.id("submit_search")).click();

            WebElement primeraTarjeta = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(".features_items .product-image-wrapper")
                    )
            );
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});", primeraTarjeta
            );
            Thread.sleep(500);

            Path capComponente = guardarCapturaElemento(
                    primeraTarjeta, carpetaCapturas.resolve("03_componente_resultado.png")
            );
            caso2.log(
                    Status.PASS,
                    "Búsqueda ejecutada y evidencia del componente capturada.",
                    MediaEntityBuilder.createScreenCaptureFromPath(
                            carpetaCapturas.getFileName() + "/" + capComponente.getFileName()
                    ).build()
            );

            // --- Escenario 3: Validación condicional de login ---
            ExtentTest caso3 = extent.createTest("Escenario 3 - Validación de Inicio de Sesión");
            driver.get("https://the-internet.herokuapp.com/login");

            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")))
                    .sendKeys("tomsmith");
            driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
            driver.findElement(By.cssSelector("button[type='submit']")).click();

            String mensajeFlash = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            ).getText().trim();

            Path capLogin = guardarCaptura(driver, carpetaCapturas.resolve("04_validacion_login.png"));

            if (mensajeFlash.contains("You logged into a secure area!")) {
                caso3.log(
                        Status.PASS,
                        "Acceso autenticado correctamente: " + mensajeFlash,
                        MediaEntityBuilder.createScreenCaptureFromPath(
                                carpetaCapturas.getFileName() + "/" + capLogin.getFileName()
                        ).build()
                );
            } else {
                caso3.log(
                        Status.FAIL,
                        "No se validó el acceso esperado. Mensaje: " + mensajeFlash,
                        MediaEntityBuilder.createScreenCaptureFromPath(
                                carpetaCapturas.getFileName() + "/" + capLogin.getFileName()
                        ).build()
                );
            }

        } catch (Exception e) {
            ExtentTest errorTest = extent.createTest("Error en Ejecución Integradora");
            errorTest.log(Status.FAIL, "Excepción capturada: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            extent.flush();
            System.out.println("Taller integrador finalizado. Reporte HTML en: " + rutaHtml.toAbsolutePath());
        }
    }

    private static Path guardarCaptura(WebDriver driver, Path destino) throws Exception {
        File temporal = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(temporal.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }

    private static Path guardarCapturaElemento(WebElement elemento, Path destino) throws Exception {
        File temporal = elemento.getScreenshotAs(OutputType.FILE);
        Files.copy(temporal.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }
}