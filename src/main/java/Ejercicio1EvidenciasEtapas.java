import org.openqa.selenium.Alert;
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

public class Ejercicio1EvidenciasEtapas {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            driver.manage().window().maximize();

            Path carpeta = Paths.get("evidencias_consulta");
            Files.createDirectories(carpeta);

            driver.get("https://www.demoblaze.com/");
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("tbodyid")));
            Path img1 = guardarCapturaPantalla(driver, carpeta.resolve("01_catalogo.png"));
            System.out.println("Paso 1 completado: Página principal cargada.");

            WebElement categoriaPhones = wait.until(
                    ExpectedConditions.elementToBeClickable(By.linkText("Phones"))
            );
            categoriaPhones.click();

            WebElement productoElegido = wait.until(
                    ExpectedConditions.elementToBeClickable(By.linkText("Nokia lumia 1520"))
            );
            productoElegido.click();

            WebElement tituloProducto = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#tbodyid .name"))
            );
            String nombreProducto = tituloProducto.getText();
            System.out.println("Paso 2 completado: Detalle visible -> " + nombreProducto);

            Path img2 = guardarCapturaPantalla(driver, carpeta.resolve("02_detalle.png"));

            WebElement btnAgregar = wait.until(
                    ExpectedConditions.elementToBeClickable(By.linkText("Add to cart"))
            );
            btnAgregar.click();

            Alert alerta = wait.until(ExpectedConditions.alertIsPresent());
            System.out.println("Alerta recibida: " + alerta.getText());
            alerta.accept();

            WebElement linkCarrito = wait.until(ExpectedConditions.elementToBeClickable(By.id("cartur")));
            linkCarrito.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//tbody[@id='tbodyid']//td[contains(text(),'" + nombreProducto + "')]")
            ));
            System.out.println("Paso 3 completado: Producto confirmado en el carrito.");

            Path img3 = guardarCapturaPantalla(driver, carpeta.resolve("03_carrito.png"));

            System.out.println("\n--- RUTAS DE EVIDENCIAS GENERADAS ---");
            System.out.println("1. " + img1.toAbsolutePath());
            System.out.println("2. " + img2.toAbsolutePath());
            System.out.println("3. " + img3.toAbsolutePath());

        } catch (Exception e) {
            System.err.println("Error en Ejercicio 1: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("Navegador cerrado correctamente.");
        }
    }

    private static Path guardarCapturaPantalla(WebDriver driver, Path destino) throws Exception {
        File temporal = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Files.copy(temporal.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino;
    }
}