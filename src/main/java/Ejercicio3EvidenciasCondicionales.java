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

public class Ejercicio3EvidenciasCondicionales {

    public static void main(String[] args) {
        WebDriver driver = new ChromeDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            driver.manage().window().maximize();

            Path carpeta = Paths.get("evidencias_condicionales");
            Files.createDirectories(carpeta);

            driver.get("https://the-internet.herokuapp.com/login");
            WebElement inputUsuario = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            WebElement inputClave = driver.findElement(By.id("password"));
            WebElement btnLogin = driver.findElement(By.cssSelector("button[type='submit']"));

            // Caso 1: Credenciales inválidas
            inputUsuario.sendKeys("usuario_invalido");
            inputClave.sendKeys("clave_incorrecta");
            btnLogin.click();

            WebElement flashInvalido = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            String textoInvalido = flashInvalido.getText().trim();
            System.out.println("Mensaje tras login inválido: " + textoInvalido);

            if (textoInvalido.contains("Your username is invalid!")) {
                Path capturaError = guardarCapturaPantalla(
                        driver, carpeta.resolve("error_login_invalido.png")
                );
                System.out.println("Evidencia guardada por error esperado: " + capturaError.toAbsolutePath());
            } else {
                System.out.println("No se capturó evidencia porque el mensaje no coincidió con error esperado.");
            }

            // Caso 2: Credenciales válidas
            inputUsuario = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            inputClave = driver.findElement(By.id("password"));
            btnLogin = driver.findElement(By.cssSelector("button[type='submit']"));

            inputUsuario.clear();
            inputUsuario.sendKeys("tomsmith");
            inputClave.clear();
            inputClave.sendKeys("SuperSecretPassword!");
            btnLogin.click();

            WebElement flashExito = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            String textoExito = flashExito.getText().trim();
            System.out.println("Mensaje tras login válido: " + textoExito);

            if (textoExito.contains("You logged into a secure area!")) {
                Path capturaExito = guardarCapturaPantalla(
                        driver, carpeta.resolve("login_exitoso.png")
                );
                System.out.println("Evidencia guardada por login exitoso: " + capturaExito.toAbsolutePath());
            } else {
                System.out.println("No se capturó evidencia porque el mensaje de éxito no apareció.");
            }

        } catch (Exception e) {
            System.err.println("Error en Ejercicio 3: " + e.getMessage());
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