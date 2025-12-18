package simple;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class SampleLocator60 {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    // Helper
    WebElement w(By by)
    {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }
    void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    // =========================
    // 1) By.id  (10 examples)
    // =========================
    @Test
    void examples_byId_10() {
        // Site: the-internet.herokuapp.com/login
        driver.get("https://the-internet.herokuapp.com/login");

        // 1) fill username by id
        w(By.id("username")).sendKeys("tomsmith");

        // 2) fill password by id
        w(By.id("password")).sendKeys("SuperSecretPassword!");

        // 3) click login button by id
        click(By.id("login"));

        // 4) verify success message container id
        Assertions.assertTrue(w(By.id("flash")).getText().contains("You logged into a secure area!"));

        // 5) click logout by id (on secure page there is "logout" button inside a link; not id, so go to other page for more id examples)
        driver.get("https://demoqa.com/text-box");

        // 6) demoqa fullName id
        w(By.id("userName")).sendKeys("Jamal Test");

        // 7) demoqa email id
        w(By.id("userEmail")).sendKeys("jamal@example.com");

        // 8) currentAddress id
        w(By.id("currentAddress")).sendKeys("NY, Example Street 10");

        // 9) permanentAddress id
        w(By.id("permanentAddress")).sendKeys("Permanent Address");

        // 10) submit button id -> result becomes visible on page
        // (Sometimes ads/overlays may block; scroll helps)
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", w(By.id("submit")));
        click(By.id("submit"));
        Assertions.assertTrue(w(By.id("output")).isDisplayed());
    }

    // =========================
    // 2) By.name  (10 examples)
    // =========================
    @Test
    void examples_byName_10() {
        // Site: saucedemo (simple + visible login results)
        driver.get("https://www.saucedemo.com/");

        // 1) username input has name="user-name"
        w(By.name("user-name")).sendKeys("standard_user");

        // 2) password input name="password"
        w(By.name("password")).sendKeys("secret_sauce");

        // 3) login button name="login-button"
        click(By.name("login-button"));

        // 4) after login, burger menu button id exists; but we stay on name: use name in an alternative way on a different page
        Assertions.assertTrue(driver.getCurrentUrl().contains("inventory"));

        // Switch to demoqa form with name attributes
        driver.get("https://demoqa.com/automation-practice-form");

        // 5) firstName name="firstName"
        w(By.name("firstName")).sendKeys("Jamal");

        // 6) lastName name="lastName"
        w(By.name("lastName")).sendKeys("Tester");

        // 7) userEmail name="userEmail"
        w(By.name("userEmail")).sendKeys("jamal@example.com");

        // 8) gender radio: locate input by name="gender" (multiple) -> pick one by list index (harder case: multiple same names)
        List<WebElement> genders = driver.findElements(By.name("gender"));
        // usually 3 inputs -> choose first visible/clickable label via JS click on input
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", genders.get(0));

        // 9) mobile number name="mobile"
        w(By.name("mobile")).sendKeys("09120000000");

        // 10) submit button id exists, but we can still finish with name-based verify: not guaranteed.
        // So: verify at least fields were filled (visible)
        Assertions.assertEquals("Jamal", driver.findElement(By.name("firstName")).getAttribute("value"));
    }

    // =========================
    // 3) By.cssSelector  (10 examples)  (includes hard cases)
    // =========================
    @Test
    void examples_cssSelector_10() {
        driver.get("https://the-internet.herokuapp.com/");

        // 1) CSS by id
        click(By.cssSelector("#content ul li a[href='/login']"));
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        // 2) CSS attribute exact match
        w(By.cssSelector("input[type='text']")).sendKeys("tomsmith");

        // 3) CSS attribute ends-with ($=) - HARD
        w(By.cssSelector("input[id$='password']")).sendKeys("SuperSecretPassword!");

        // 4) CSS by button type + class
        click(By.cssSelector("button.radius"));

        // 5) CSS contains substring (*=) - HARD (flash message id=flash)
        Assertions.assertTrue(w(By.cssSelector("div[id*='flash']")).isDisplayed());

        // 6) CSS starts-with (^=) - HARD
        // links that start with /secure maybe not now; switch page
        driver.get("https://the-internet.herokuapp.com/checkboxes");

        // 7) CSS nth-of-type - HARD (second checkbox)
        WebElement second = w(By.cssSelector("#checkboxes input:nth-of-type(2)"));
        if (!second.isSelected()) second.click();
        Assertions.assertTrue(second.isSelected());

        // 8) CSS direct child (>) - HARD
        driver.get("https://the-internet.herokuapp.com/tables");
        Assertions.assertTrue(w(By.cssSelector("#table1 > tbody > tr:nth-child(1) > td:nth-child(1)")).isDisplayed());

        // 9) CSS adjacent sibling (+) - HARD (label next to input isn't always; use another page: add/remove elements)
        driver.get("https://the-internet.herokuapp.com/add_remove_elements/");
        click(By.cssSelector("button[onclick='addElement()']"));
        Assertions.assertTrue(w(By.cssSelector("#elements button.added-manually")).isDisplayed());

        // 10) CSS :not selector - HARD
        // Ensure we can find a button not having a class (example: find any button that is not 'added-manually' (the Add button))
        WebElement addBtn = w(By.cssSelector("button:not(.added-manually)"));
        Assertions.assertEquals("Add Element", addBtn.getText().trim());
    }

    // =========================
    // 4) By.className  (10 examples)  (with pitfalls)
    // =========================
    @Test
    void examples_className_10() {
        driver.get("https://the-internet.herokuapp.com/login");

        // 1) header title class "subheader"
        Assertions.assertTrue(w(By.className("subheader")).getText().contains("Secure Area"));

        // 2) input with class "radius" exists? button has radius
        click(By.className("radius")); // login button (will fail without creds, but click happens)

        // 3) flash message class "flash"
        Assertions.assertTrue(w(By.className("flash")).isDisplayed());

        // 4) on homepage, there are many links. Use className on another page
        driver.get("https://the-internet.herokuapp.com/notification_message_rendered");

        // 5) click link by className "example" contains content; verify container
        Assertions.assertTrue(w(By.className("example")).isDisplayed());

        // 6) click the only link in example via className container + css inside (className used to scope)
        WebElement box = w(By.className("example"));
        box.findElement(By.cssSelector("a")).click();

        // 7) message content appears in div id=flash; but use className again: "flash"
        Assertions.assertTrue(w(By.className("flash")).isDisplayed());

        // 8) demoqa: buttons often have class "btn"
        driver.get("https://demoqa.com/buttons");
        List<WebElement> btns = driver.findElements(By.className("btn"));
        Assertions.assertTrue(btns.size() > 0);

        // 9) HARD-ish: using className in a list (multiple elements same class) -> pick by index
        // Click first "btn" (may be "Double Click Me" etc. depends on DOM; use safer: locate by id via css then click, but keep className example)
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btns.get(0));
        btns.get(0).click();

        // 10) Validate we can still locate result container by className "mt-4" (might exist multiple)
        List<WebElement> mt4 = driver.findElements(By.className("mt-4"));
        Assertions.assertTrue(mt4.size() >= 1);
    }

    // =========================
    // 5) By.linkText / partialLinkText  (10 examples)
    // =========================
    @Test
    void examples_linkText_10() {
        driver.get("https://the-internet.herokuapp.com/");

        // 1) linkText exact
        driver.findElement(By.linkText("Form Authentication")).click();
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        // 2) back home
        driver.navigate().back();

        // 3) partialLinkText
        driver.findElement(By.partialLinkText("Check")).click(); // "Checkboxes"
        Assertions.assertTrue(driver.getCurrentUrl().contains("/checkboxes"));

        // 4) back
        driver.navigate().back();

        // 5) linkText another exact
        driver.findElement(By.linkText("Add/Remove Elements")).click();
        Assertions.assertTrue(driver.getCurrentUrl().contains("/add_remove_elements"));

        // 6) open new page via partialLinkText
        driver.get("https://the-internet.herokuapp.com/");
        driver.findElement(By.partialLinkText("Drop")).click(); // "Dropdown"
        Assertions.assertTrue(driver.getCurrentUrl().contains("/dropdown"));

        // 7) linkText: "File Upload"
        driver.get("https://the-internet.herokuapp.com/");
        driver.findElement(By.linkText("File Upload")).click();
        Assertions.assertTrue(driver.getCurrentUrl().contains("/upload"));

        // 8) linkText: "JavaScript Alerts"
        driver.get("https://the-internet.herokuapp.com/");
        driver.findElement(By.linkText("JavaScript Alerts")).click();
        Assertions.assertTrue(driver.getCurrentUrl().contains("/javascript_alerts"));

        // 9) partial: "JavaScript"
        driver.get("https://the-internet.herokuapp.com/");
        driver.findElement(By.partialLinkText("JavaScript")).click();
        Assertions.assertTrue(driver.getCurrentUrl().contains("/javascript_alerts"));

        // 10) linkText: "Multiple Windows"
        driver.get("https://the-internet.herokuapp.com/");
        driver.findElement(By.linkText("Multiple Windows")).click();
        Assertions.assertTrue(driver.getCurrentUrl().contains("/windows"));
    }

    // =========================
    // 6) By.xpath  (10 examples)  (includes hard axes/contains)
    // =========================
    @Test
    void examples_xpath_10() {
        driver.get("https://the-internet.herokuapp.com/login");

        // 1) XPath by @id
        w(By.xpath("//*[@id='username']")).sendKeys("tomsmith");

        // 2) XPath by @name (if any) - here use @id again but different style
        w(By.xpath("//input[@id='password']")).sendKeys("SuperSecretPassword!");

        // 3) XPath by text() - click Login button by its text (HARD-ish because normalize-space)
        click(By.xpath("//button[normalize-space()='Login']"));

        // 4) verify flash contains text using contains()
        Assertions.assertTrue(w(By.xpath("//div[contains(@id,'flash')]")).getText().contains("You logged into a secure area!"));

        // 5) HARD: following-sibling axis (go to tables)
        driver.get("https://the-internet.herokuapp.com/tables");
        // Find cell "Last Name" header then its following sibling header
        WebElement header2 = w(By.xpath("//table[@id='table1']//span[normalize-space()='Last Name']/ancestor::th/following-sibling::th[1]"));
        Assertions.assertTrue(header2.getText().contains("First Name"));

        // 6) HARD: ancestor axis (find a link inside a row, go up to row)
        WebElement row = w(By.xpath("//table[@id='table1']//a[normalize-space()='edit']/ancestor::tr"));
        Assertions.assertTrue(row.getText().contains("edit"));

        // 7) HARD: starts-with (IDs can be dynamic in real apps؛ مثال آموزشی)
        driver.get("https://demoqa.com/text-box");
        w(By.xpath("//input[starts-with(@id,'user')]")).sendKeys("StartsWithExample"); // matches userName first

        // 8) HARD: contains + AND conditions
        WebElement email = w(By.xpath("//input[contains(@id,'Email') and @type='email']"));
        email.clear();
        email.sendKeys("x@y.com");

        // 9) HARD: position() / index (use add/remove elements)
        driver.get("https://the-internet.herokuapp.com/add_remove_elements/");
        click(By.xpath("//button[@onclick='addElement()']"));
        click(By.xpath("//button[@onclick='addElement()']"));
        // click first delete button among many
        click(By.xpath("(//button[contains(@class,'added-manually')])[1]"));
        List<WebElement> remain = driver.findElements(By.xpath("//button[contains(@class,'added-manually')]"));
        Assertions.assertEquals(1, remain.size());

        // 10) HARD: relative path from a label text to an input (common in real apps)
        driver.get("https://the-internet.herokuapp.com/forgot_password");
        // label "E-mail" then next input
        w(By.xpath("//label[normalize-space()='E-mail']/following::input[1]")).sendKeys("a@b.com");
        click(By.xpath("//button[contains(.,'Retrieve password')]"));
        Assertions.assertTrue(w(By.xpath("//h1[normalize-space()='Internal Server Error']")).isDisplayed()
                || driver.getPageSource().contains("Internal Server Error")); // expected on this demo site
    }
}
