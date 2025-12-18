package report;

/*
 * ONE-CLASS “PROJECT” (Professional Version):
 * ------------------------------------------
 * JUnit 5 + Selenium + WebDriverManager + Allure
 *
 * What this single class includes:
 *   Multiple real scenarios on SauceDemo:
 *     1) Successful login (SMOKE)
 *     2) Invalid login (NEGATIVE, Parameterized)
 *     3) Locked out user (NEGATIVE, Parameterized)
 *     4) Add to cart (REGRESSION)
 *
 *   Allure reporting:
 *     - Epic / Feature / Story / Severity / Description
 *     - Step-level reporting (@Step)
 *     - Screenshot attachments:
 *         a) On every step (optional but enabled here)
 *         b) On failure (screenshot + URL + page source + exception)
 *
 *   Execution control:
 *     - JUnit tags: @Tag("smoke"), @Tag("regression"), @Tag("negative")
 *     - Retry (controlled) for flaky tests:
 *         - Retries only tests tagged with "flaky"
 *         - You can set retry count by system property: -Dretry=1 (default 1)
 *
 * REQUIRED Maven Dependencies (pom.xml):
 *  - org.seleniumhq.selenium:selenium-java
 *  - org.junit.jupiter:junit-jupiter (and junit-jupiter-params for ParameterizedTest)
 *  - io.github.bonigarcia:webdrivermanager
 *  - io.qameta.allure:allure-junit5
 *
 * Running examples:
 *  - Run all tests:
 *      mvn test
 *
 *  - Run only smoke tests:
 *      mvn test -Dgroups=smoke
 *
 *  - Run only regression tests:
 *      mvn test -Dgroups=regression
 *
 *  - Run smoke + regression:
 *      mvn test -Dgroups=smoke,regression
 *
 *  - Retry flaky tests 2 times:
 *      mvn test -Dretry=2
 *
 * Generating Allure report:
 *  - allure serve target/allure-results
 *
 * IMPORTANT Surefire Config (pom.xml):
 *  Put this into maven-surefire-plugin <configuration>:
 *
 *    <properties>
 *      <configurationParameters>
 *        junit.jupiter.tags.include=${groups}
 *      </configurationParameters>
 *    </properties>
 *
 * Then you can use -Dgroups=smoke (or regression, negative, etc.)
 *
 * NOTE:
 *  - We intentionally set implicit wait to 0 and use explicit waits (best practice).
 *  - Never attach real passwords in real projects. We mask them here.
 */

import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.stream.Stream;

@Epic("SauceDemo UI Automation")
@ExtendWith(AllureSingleClassProProjectTest.AllureFailureAttachments.class)
@ExtendWith(AllureSingleClassProProjectTest.RetryIfFlakyExtension.class)
@TestMethodOrder(MethodOrderer.DisplayName.class)
public class AllureSingleClassProProjectTest {

    // ---------------------------
    // WebDriver objects
    // ---------------------------
    private WebDriver driver;
    private WebDriverWait wait;

    // ---------------------------
    // Constants
    // ---------------------------
    private static final String BASE_URL = "https://www.saucedemo.com/";
    private static final String VALID_USER = "standard_user";
    private static final String VALID_PASS = "secret_sauce";
    private static final String LOCKED_USER = "locked_out_user";

    // ---------------------------
    // Locators
    // ---------------------------
    private static final By USERNAME = By.name("user-name");
    private static final By PASSWORD = By.name("password");
    private static final By LOGIN_BTN = By.name("login-button");
    private static final By ERROR_BOX = By.cssSelector("[data-test='error']");
    private static final By INVENTORY_CONTAINER = By.id("inventory_container");
    private static final By INVENTORY_ITEM = By.cssSelector(".inventory_item");
    private static final By CART_BADGE = By.cssSelector(".shopping_cart_badge");

    // ---------------------------
    // Setup / Teardown
    // ---------------------------
    @BeforeEach
    void setUp() {
        // Auto-resolve ChromeDriver
        WebDriverManager.chromedriver().setup();

        // Start browser
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Best practice: implicit wait = 0 when using explicit waits
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0));

        // Explicit wait
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    // =========================================================
    // TESTS
    // =========================================================

    @Test
    @DisplayName("01 - SMOKE - Successful login redirects to Inventory")
    @Tag("smoke")
    @Feature("Login")
    @Story("Successful login with valid credentials")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        Steps:
          1) Open login page
          2) Enter valid username/password
          3) Click Login
        Expected:
          - Inventory page loads (URL contains inventory)
          - Inventory container is visible
    """)
    void smoke_successful_login_should_open_inventory() {
        openLoginPage();
        loginAs(VALID_USER, VALID_PASS);

        assertInventoryPageLoaded();
        attachText("Scenario", "Successful login");
    }

    @ParameterizedTest(name = "02 - NEGATIVE - Invalid login: user={0}, pass={1}")
    @MethodSource("invalidCredentialsProvider")
    @Tag("negative")
    @Tag("regression")
    @Feature("Login")
    @Story("Login failure with invalid credentials")
    @Severity(SeverityLevel.NORMAL)
    @Description("""
        Validate login fails for invalid credentials.
        Expected:
          - Error message is shown
          - User stays on login page (URL does NOT contain inventory)
    """)
    void negative_invalid_login_should_show_error(String user, String pass) {
        openLoginPage();
        loginAs(user, pass);

        assertErrorVisible();
        Assertions.assertFalse(driver.getCurrentUrl().contains("inventory"),
                "User should NOT be redirected to inventory with invalid credentials.");

        attachText("Scenario", "Invalid login (negative)");
        attachText("Username", user);
    }

    static Stream<Arguments> invalidCredentialsProvider() {
        return Stream.of(
                Arguments.of("standard_user", "wrong_pass"),
                Arguments.of("wrong_user", "secret_sauce"),
                Arguments.of("wrong_user", "wrong_pass"),
                Arguments.of("", "secret_sauce"),
                Arguments.of("standard_user", "")
        );
    }

    @ParameterizedTest(name = "03 - NEGATIVE - Locked out user: user={0}")
    @ValueSource(strings = {LOCKED_USER})
    @Tag("negative")
    @Tag("regression")
    @Feature("Login")
    @Story("Locked out user cannot login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        Validate locked_out_user cannot login.
        Expected:
          - Error message is shown
          - Inventory is not accessible
    """)
    void negative_locked_out_user_should_be_blocked(String lockedUser) {
        openLoginPage();
        loginAs(lockedUser, VALID_PASS);

        assertErrorVisible();
        String err = waitVisible(ERROR_BOX).getText().toLowerCase();
        Assertions.assertTrue(err.contains("locked out"),
                "Error message should mention locked out user.");
        Assertions.assertFalse(driver.getCurrentUrl().contains("inventory"),
                "Locked out user should not reach inventory.");

        attachText("Scenario", "Locked out user (negative)");
    }

    @Test
    @DisplayName("04 - REGRESSION - Add one item to cart shows badge=1")
    @Tag("regression")
    @Feature("Cart")
    @Story("Add item to cart after successful login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("""
        Steps:
          1) Login successfully
          2) Add first product to cart
        Expected:
          - Cart badge appears and equals 1
    """)
    void regression_add_to_cart_should_show_badge_one() {
        openLoginPage();
        loginAs(VALID_USER, VALID_PASS);
        assertInventoryPageLoaded();

        addFirstItemToCart();
        assertCartBadge("1");

        attachText("Scenario", "Add to cart");
    }

    // =========================================================
    // ALLURE STEPS (with step screenshots)
    // =========================================================

    @Step("Open SauceDemo login page")
    void openLoginPage() {
        driver.get(BASE_URL);
        attachText("Page Title", safeGetTitle());
        attachStepScreenshot("After opening login page");
    }

    @Step("Login as user='{username}'")
    void loginAs(String username, String password) {
        // Enter username
        WebElement userInput = waitVisible(USERNAME);
        userInput.clear();
        userInput.sendKeys(username);

        attachText("Entered Username", username);

        // Enter password (masked)
        WebElement passInput = waitVisible(PASSWORD);
        passInput.clear();
        passInput.sendKeys(password);

        attachText("Entered Password (masked)", password == null || password.isEmpty() ? "(empty)" : "********");

        attachStepScreenshot("After filling credentials");

        // Click login
        waitClickable(LOGIN_BTN).click();
        attachStepScreenshot("After clicking login");
    }

    @Step("Verify inventory page loaded (URL contains 'inventory' and container visible)")
    void assertInventoryPageLoaded() {
        wait.until(ExpectedConditions.urlContains("inventory"));
        WebElement container = waitVisible(INVENTORY_CONTAINER);

        Assertions.assertTrue(driver.getCurrentUrl().contains("inventory"),
                "Expected to be on inventory page (URL should contain 'inventory').");
        Assertions.assertTrue(container.isDisplayed(),
                "Expected inventory container to be visible.");

        attachText("Final URL", safeGetUrl());
        attachStepScreenshot("Inventory page visible");
    }

    @Step("Verify error message is visible")
    void assertErrorVisible() {
        WebElement err = waitVisible(ERROR_BOX);
        Assertions.assertTrue(err.isDisplayed(), "Error box should be visible on login failure.");

        attachText("Login Error Text", err.getText());
        attachStepScreenshot("Error message visible");
    }

    @Step("Add first inventory item to cart")
    void addFirstItemToCart() {
        // Wait until at least one item exists
        wait.until(d -> d.findElements(INVENTORY_ITEM).size() > 0);

        WebElement firstItem = driver.findElements(INVENTORY_ITEM).get(0);

        // Within the first item, click its "Add to cart" button
        WebElement addBtn = firstItem.findElement(By.cssSelector("button.btn_inventory"));
        addBtn.click();

        attachStepScreenshot("After adding first item to cart");
    }

    @Step("Verify cart badge equals '{expected}'")
    void assertCartBadge(String expected) {
        WebElement badge = waitVisible(CART_BADGE);
        Assertions.assertEquals(expected, badge.getText().trim(), "Cart badge count should match.");
        attachStepScreenshot("Cart badge displayed");
    }

    // =========================================================
    // WAIT HELPERS
    // =========================================================
    private WebElement waitVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    private WebElement waitClickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    // =========================================================
    // ALLURE ATTACHMENTS
    // =========================================================

    @Attachment(value = "{name}", type = "text/plain")
    static String attachText(String name, String value) {
        return value == null ? "null" : value;
    }

    @Attachment(value = "{name}", type = "image/png")
    byte[] attachStepScreenshot(String name) {
        // Step screenshots: always useful for debugging and business reports
        try {
            return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        } catch (Exception e) {
            return new byte[0];
        }
    }

    // Safe getters (avoid rare failures in reporting)
    private String safeGetUrl() {
        try { return driver.getCurrentUrl(); } catch (Exception e) { return "URL not available: " + e.getMessage(); }
    }
    private String safeGetTitle() {
        try { return driver.getTitle(); } catch (Exception e) { return "Title not available: " + e.getMessage(); }
    }

    // =========================================================
    // FAILURE ATTACHMENTS (Screenshot + URL + Page Source + Exception)
    // =========================================================
    public static class AllureFailureAttachments implements TestWatcher {

        @Override
        public void testFailed(ExtensionContext context, Throwable cause) {
            Object instance = context.getRequiredTestInstance();
            if (!(instance instanceof AllureSingleClassProProjectTest test)) return;

            attachFailureScreenshot(test.driver);
            attachFailureUrl(test.driver);
            attachFailurePageSource(test.driver);
            attachFailureException(cause);
        }

        @Attachment(value = "Failure Screenshot", type = "image/png")
        private byte[] attachFailureScreenshot(WebDriver driver) {
            if (driver == null) return new byte[0];
            try {
                return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            } catch (Exception e) {
                return new byte[0];
            }
        }

        @Attachment(value = "Failure URL", type = "text/plain")
        private String attachFailureUrl(WebDriver driver) {
            if (driver == null) return "Driver was null";
            try {
                return driver.getCurrentUrl();
            } catch (Exception e) {
                return "Could not read URL: " + e.getMessage();
            }
        }

        @Attachment(value = "Failure Page Source", type = "text/html")
        private String attachFailurePageSource(WebDriver driver) {
            if (driver == null) return "<!-- Driver was null -->";
            try {
                return driver.getPageSource();
            } catch (Exception e) {
                return "<!-- Could not read page source: " + e.getMessage() + " -->";
            }
        }

        @Attachment(value = "Failure Exception", type = "text/plain")
        private String attachFailureException(Throwable t) {
            return t == null ? "No exception provided" : t.toString();
        }
    }

    // =========================================================
    // RETRY (Controlled) - retries ONLY tests tagged with "flaky"
    // =========================================================
    public static class RetryIfFlakyExtension implements InvocationInterceptor {

        @Override
        public void interceptTestMethod(Invocation<Void> invocation,
                                        ReflectiveInvocationContext<Method> invocationContext,
                                        ExtensionContext extensionContext) throws Throwable {

            // Only retry tests explicitly tagged as "flaky"
            boolean isFlaky = extensionContext.getTags().contains("flaky");
            if (!isFlaky) {
                invocation.proceed();
                return;
            }

            // Retry count controlled by system property: -Dretry=2
            int retries = parseIntOrDefault(System.getProperty("retry"), 1);

            Throwable last = null;
            for (int attempt = 1; attempt <= (retries + 1); attempt++) {
                try {
                    attachRetryInfo("Retry Attempt", "Attempt " + attempt + " of " + (retries + 1));
                    invocation.proceed();
                    return; // passed
                } catch (Throwable t) {
                    last = t;
                    attachRetryInfo("Retry Failure", "Attempt " + attempt + " failed: " + t.getClass().getSimpleName());
                    // try again (if attempts remain)
                }
            }

            // If all attempts failed, throw last error
            throw last;
        }

        private static int parseIntOrDefault(String s, int def) {
            try { return Integer.parseInt(s); } catch (Exception e) { return def; }
        }

        @Attachment(value = "{name}", type = "text/plain")
        static String attachRetryInfo(String name, String value) {
            return value;
        }
    }
}
