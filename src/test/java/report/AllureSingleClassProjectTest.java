package report;

/*
 * Single-file “project” example: JUnit 5 + Selenium + Allure
 * ---------------------------------------------------------
 * What you get in ONE class:
 *  - A real end-to-end scenario (SauceDemo login)
 *  - Allure annotations (Epic/Feature/Story/Severity/Description)
 *  - Allure step reporting (@Step)
 *  - Automatic screenshot attachment to Allure on test failure (JUnit5 Extension)
 *  - Clean WebDriver setup/teardown
 *
 * IMPORTANT (Dependencies you must have in pom.xml):
 *
 * 1) Selenium + JUnit5 + WebDriverManager:
 *    - org.seleniumhq.selenium:selenium-java
 *    - org.junit.jupiter:junit-jupiter
 *    - io.github.bonigarcia:webdrivermanager
 *
 * 2) Allure JUnit5 adapter:
 *    - io.qameta.allure:allure-junit5
 *
 * How to run:
 *  - mvn test
 *  - allure serve target/allure-results
 *
 * Notes:
 *  - This class intentionally uses explicit waits only (implicit = 0).
 *  - If you don’t have Allure CLI installed, install it (e.g., choco install allure on Windows).
 */

import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;

@Epic("Authentication")                 // High-level business area
@Feature("Login")                       // Feature under test
@Severity(SeverityLevel.CRITICAL)       // How critical is this test
@DisplayName("Allure + JUnit5 + Selenium (Single Class Project)")
@ExtendWith(AllureSingleClassProjectTest.AllureFailureAttachments.class) // Attach screenshot on failure
public class AllureSingleClassProjectTest {

    // WebDriver instance used by all steps in this test class
    private WebDriver driver;

    // Explicit wait instance (recommended for stable UI tests)
    private WebDriverWait wait;

    // =========================
    // Test Lifecycle (Setup/Teardown)
    // =========================

    @BeforeEach
    void setUp() {
        // Setup ChromeDriver automatically (no manual driver exe needed)
        WebDriverManager.chromedriver().setup();

        // Create driver and maximize window for stable interactions
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Best practice: keep implicit wait at 0 when using explicit waits
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0));

        // Explicit wait with a reasonable timeout
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    @AfterEach
    void tearDown() {
        // Always close the browser to avoid resource leaks
        if (driver != null) {
            driver.quit();
        }
    }

    // =========================
    // The Real Scenario (End-to-End)
    // =========================

    @Test
    @Story("Successful login with valid credentials")
    @Description("""
        Scenario:
         1) Open SauceDemo login page
         2) Enter valid username/password
         3) Click Login
         4) Verify user is redirected to inventory page
         
        Expected:
         - URL contains 'inventory'
         - Inventory container is visible
    """)
    @DisplayName("E2E: Successful login on SauceDemo (with Allure steps)")
    void successful_login_should_navigate_to_inventory() {

        // Use Allure steps to make report readable and “business friendly”
        openLoginPage();
        enterUsername("standard_user");
        enterPassword("secret_sauce");
        clickLogin();
        verifyInventoryPage();
    }

    // =========================
    // Allure Steps (Each shows up as a step in the report)
    // =========================

    @Step("Open SauceDemo login page")
    void openLoginPage() {
        driver.get("https://www.saucedemo.com/");

        // Optional: record page title in Allure
        Allure.addAttachment("Page Title", driver.getTitle());
    }

    @Step("Enter username: {username}")
    void enterUsername(String username) {
        WebElement user = waitVisible(By.name("user-name"));
        user.clear();
        user.sendKeys(username);

        // Attach value as text (helpful for debugging)
        Allure.addAttachment("Entered Username", username);
    }

    @Step("Enter password")
    void enterPassword(String password) {
        WebElement pass = waitVisible(By.name("password"));
        pass.clear();
        pass.sendKeys(password);

        // NEVER attach real passwords in real projects.
        // For demo purposes only, we attach a masked value:
        Allure.addAttachment("Entered Password (masked)", "********");
    }

    @Step("Click Login button")
    void clickLogin() {
        WebElement loginBtn = waitClickable(By.name("login-button"));
        loginBtn.click();
    }

    @Step("Verify inventory page is displayed")
    void verifyInventoryPage() {
        // Wait until URL changes to inventory
        wait.until(ExpectedConditions.urlContains("inventory"));

        // Verify inventory container is visible
        WebElement inventoryContainer = waitVisible(By.id("inventory_container"));

        Assertions.assertTrue(
                driver.getCurrentUrl().contains("inventory"),
                "User should be redirected to inventory page (URL should contain 'inventory')."
        );

        Assertions.assertTrue(
                inventoryContainer.isDisplayed(),
                "Inventory container should be visible after successful login."
        );

        // Attach the final URL for a clean report
        Allure.addAttachment("Final URL", driver.getCurrentUrl());
    }

    // =========================
    // Small Wait Helpers (keep your test code clean)
    // =========================

    // Wait until element is visible and return it
    private WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    // Wait until element is clickable and return it
    private WebElement waitClickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    // =========================
    // JUnit5 Extension: Attach screenshot (and page source) on Failure
    // =========================

    public static class AllureFailureAttachments implements TestWatcher {

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            // Get the test instance to access its WebDriver
            Object instance = context.getRequiredTestInstance();

            // We only handle screenshots for this test class
            if (!(instance instanceof AllureSingleClassProjectTest test)) return;

            // Attach useful debugging artifacts
            attachFailureScreenshot(test.driver);
            attachFailureUrl(test.driver);
            attachFailurePageSource(test.driver);
            attachFailureException(cause);
        }

        // Attach screenshot to Allure report
        @Attachment(value = "Failure Screenshot", type = "image/png")
        private byte[] attachFailureScreenshot(WebDriver driver) {
            if (driver == null) return new byte[0];
            try {
                return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            } catch (Exception e) {
                return new byte[0];
            }
        }

        // Attach current URL to Allure report
        @Attachment(value = "Failure URL", type = "text/plain")
        private String attachFailureUrl(WebDriver driver) {
            if (driver == null) return "Driver was null";
            try {
                return driver.getCurrentUrl();
            } catch (Exception e) {
                return "Could not read URL: " + e.getMessage();
            }
        }

        // Attach page source to Allure report (can be large, but very useful)
        @Attachment(value = "Failure Page Source", type = "text/html")
        private String attachFailurePageSource(WebDriver driver) {
            if (driver == null) return "<!-- Driver was null -->";
            try {
                return driver.getPageSource();
            } catch (Exception e) {
                return "<!-- Could not read page source: " + e.getMessage() + " -->";
            }
        }

        // Attach exception stack trace (as text) to Allure report
        @Attachment(value = "Failure Exception", type = "text/plain")
        private String attachFailureException(Throwable t) {
            if (t == null) return "No exception provided";
            return t.toString();
        }
    }
}
