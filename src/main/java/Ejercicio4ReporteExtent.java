import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.By;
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

public class Ejercicio4ReporteExtent {

    public static void main(String[] args) {
        Path carpetaReporte = Paths.get("reporte_extent_ej4");
        Path carpetaCapturas = carpetaReporte.resolve("capturas");
        Path rutaHtml = carpetaReporte.resolve("reporte_evidencias.html");

        ExtentSparkReporter spark = new ExtentSparkReporter(rutaHtml.toString());
        spark.config().setDocumentTitle("Reporte de Evidencias - Ejercicio 4");
        spark.config().setReportName("Evidencias Automatizadas con Selenium y ExtentReports");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Estudiante", "Emyl Morales");
        extent.setSystemInfo("Programa", "ADSO - SENA");
        extent.setSystemInfo("Navegador", "Google Chrome");

        ExtentTest test = extent.createTest("Flujo de Búsqueda y Validación con Evidencias");

        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            Files.createDirectories(carpetaCapturas);
            driver.manage().window().maximize();

            driver.get("https://the-internet.herokuapp.com/login");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
            Path cap1 = guardarCaptura(driver, carpetaCapturas.resolve("01_pantalla_login.png"));
            test.log(
                    Status.PASS,
                    "Formulario de inicio de sesión cargado correctamente.",
                    MediaEntityBuilder.createScreenCaptureFromPath(
                            carpetaCapturas.getFileName() + "/" + cap1.getFileName()
                    ).build()
            );

            driver.findElement(By.id("username")).sendKeys("tomsmith");
            driver.findElement(By.id("password")).sendKeys("SuperSecretPassword!");
            driver.findElement(By.cssSelector("button[type='submit']")).click();

            WebElement flash = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash")));
            String mensaje = flash.getText().trim();
            Path cap2 = guardarCaptura(driver, carpetaCapturas.resolve("02_resultado_login.png"));

            if (mensaje.contains("You logged into a secure area!")) {
                test.log(
                        Status.PASS,
                        "Login exitoso validado: " + mensaje,
                        MediaEntityBuilder.createScreenCaptureFromPath(
                                carpetaCapturas.getFileName() + "/" + cap2.getFileName()
                        ).build()
                );
            } else {
                test.log(
                        Status.FAIL,
                        "Mensaje inesperado tras login: " + mensaje,
                        MediaEntityBuilder.createScreenCaptureFromPath(
                                carpetaCapturas.getFileName() + "/" + cap2.getFileName()
                        ).build()
                );
            }

        } catch (Exception e) {
            test.log(Status.FAIL, "Error durante la ejecución: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            extent.flush();
            System.out.println("Reporte generado en: " + rutaHtml.toAbsolutePath());
        }
    }

    private static Path guardarCaptura(WebDriver driver, Path destino) throws Exception {
        File temporal = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(temporal.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }
}