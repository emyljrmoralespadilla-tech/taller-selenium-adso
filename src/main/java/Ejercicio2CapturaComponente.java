import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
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

public class Ejercicio2CapturaComponente {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            driver.manage().window().maximize();

            driver.get("https://automationexercise.com/products");
            WebElement tarjetaProducto = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            By.cssSelector(".features_items .product-image-wrapper")
                    )
            );

            // Desplazar la tarjeta al centro de la ventana para asegurar el renderizado
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});", tarjetaProducto
            );
            Thread.sleep(600);

            System.out.println("Listado de productos visible.");

            Path carpeta = Paths.get("capturas_componentes");
            Files.createDirectories(carpeta);

            File capturaTarjeta = tarjetaProducto.getScreenshotAs(OutputType.FILE);
            Path rutaTarjeta = carpeta.resolve("tarjeta_producto.png");
            Files.copy(capturaTarjeta.toPath(), rutaTarjeta, StandardCopyOption.REPLACE_EXISTING);

            WebElement campoBusqueda = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("search_product"))
            );
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});", campoBusqueda
            );
            Thread.sleep(400);

            File capturaBusqueda = campoBusqueda.getScreenshotAs(OutputType.FILE);
            Path rutaBusqueda = carpeta.resolve("campo_busqueda.png");
            Files.copy(capturaBusqueda.toPath(), rutaBusqueda, StandardCopyOption.REPLACE_EXISTING);

            if (Files.exists(rutaTarjeta) && Files.exists(rutaBusqueda)) {
                System.out.println("Ambos archivos PNG fueron generados correctamente:");
                System.out.println("- Archivo 1: " + rutaTarjeta.getFileName() + " -> " + rutaTarjeta.toAbsolutePath());
                System.out.println("- Archivo 2: " + rutaBusqueda.getFileName() + " -> " + rutaBusqueda.toAbsolutePath());
            } else {
                System.out.println("Advertencia: Uno de los archivos no se encontró.");
            }

        } catch (Exception e) {
            System.err.println("Error en Ejercicio 2: " + e.getMessage());
            e.printStackTrace();
        } finally {
            driver.quit();
            System.out.println("Navegador cerrado correctamente.");
        }
    }
}