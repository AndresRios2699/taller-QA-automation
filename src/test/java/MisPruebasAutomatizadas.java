import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
// --- CAMBIO AQUÍ: Usamos Edge en vez de Chrome ---
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
// ------------------------------------------------
import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MisPruebasAutomatizadas {

    private WebDriver driver;

    // --- CONFIGURACIÓN PREVIA ---
    // Esto se ejecuta ANTES de cada prueba
    @BeforeEach
    public void prepararAmbiente() {
        // 1. Configurar el driver de Edge automáticamente
        System.setProperty("webdriver.edge.driver", "C:\\Users\\arios\\IdeaProjects\\TallerAutomatizacion\\msedgedriver.exe");

        // 2. Configurar opciones de Edge
        EdgeOptions opciones = new EdgeOptions();

        // Argumentos para evitar errores comunes y crashes
        opciones.addArguments("--remote-allow-origins=*");
        opciones.addArguments("--start-maximized"); // Abrir pantalla completa

        // NOTA: Si quieres verlo funcionar, deja comentada la línea de abajo.
        // Para Jenkins (servidor), descoméntala después.
        // opciones.addArguments("--headless");

        // 3. Iniciar el navegador Edge
        driver = new EdgeDriver(opciones);
    }

    // --- PRUEBA 1: FORMULARIO WEB ---
    @Test
    @DisplayName("Test de Formulario: Login Correcto")
    public void probarLoginWeb() {
        System.out.println("Iniciando prueba web...");

        // 1. Navegar a la página
        driver.get("https://the-internet.herokuapp.com/login");

        // 2. Encontrar los elementos (cajas de texto y botón)
        WebElement usuario = driver.findElement(By.id("username"));
        WebElement clave = driver.findElement(By.id("password"));
        WebElement boton = driver.findElement(By.cssSelector("button[type='submit']"));

        // 3. Escribir y dar clic
        usuario.sendKeys("tomsmith");
        clave.sendKeys("SuperSecretPassword!");
        boton.click();

        // 4. Validar (Aserción)
        WebElement mensajeExito = driver.findElement(By.id("flash"));
        String textoMensaje = mensajeExito.getText();

        // Verificamos que el mensaje contenga el texto de éxito
        assertTrue(textoMensaje.contains("You logged into a secure area"),
                "Error: El mensaje de login no apareció.");

        System.out.println("✅ Prueba Web Pasó: Login exitoso.");
    }

    // --- PRUEBA 2: API REST ---
    @Test
    @DisplayName("Test de API: Consultar Usuario")
    public void probarApiRest() {
        System.out.println("Iniciando prueba de API...");

        // Usamos RestAssured para hacer la petición
        given()
                .baseUri("https://jsonplaceholder.typicode.com") // URL Base
                .when()
                .get("/users/1") // Hacemos un GET al usuario 1
                .then()
                .statusCode(200) // 1. Validamos que la página responda OK (200)
                .body("name", equalTo("Leanne Graham")) // 2. Validamos que el nombre sea correcto
                .body("email", containsString("@")); // 3. Validamos que el email tenga arroba

        System.out.println("✅ Prueba API Pasó: Datos correctos.");
    }

    // --- LIMPIEZA ---
    // Esto se ejecuta DESPUÉS de cada prueba
    @AfterEach
    public void cerrarNavegador() {
        if (driver != null) {
            driver.quit(); // Cierra Chrome para no dejar procesos abiertos
        }
    }
}