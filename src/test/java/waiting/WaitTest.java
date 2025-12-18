package waiting;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.List;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class WaitTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // حرفه‌ای: implicit = 0 (تا Explicit/Fluent رفتار عجیب نده)
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));

        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
    }

    @AfterEach
    void teardown() {
        if (driver != null) driver.quit();
    }

    // helpers
    WebElement v(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }
    WebElement c(By by) { return wait.until(ExpectedConditions.elementToBeClickable(by)); }
    void click(By by) { c(by).click(); }

    // 1) visibilityOfElementLocated
    @Test @Order(1)
    void wait_visibility() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement username = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username")));
        username.sendKeys("tomsmith");
        Assertions.assertEquals("tomsmith", username.getAttribute("value"));
    }

    // 2) elementToBeClickable
    @Test @Order(2)
    void wait_clickable() {
        driver.get("https://the-internet.herokuapp.com/login");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("username"))).sendKeys("tomsmith");
        wait.until(ExpectedConditions.elementToBeClickable(By.id("password"))).sendKeys("SuperSecretPassword!");
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button.radius"))).click();
        Assertions.assertTrue(v(By.id("flash")).getText().contains("logged into"));
    }

    // 3) presenceOfElementLocated (وجود در DOM، نه لزوماً visible)
    @Test @Order(3)
    void wait_presence() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");
        click(By.cssSelector("#start button"));
        WebElement hello = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#finish h4")));
        Assertions.assertEquals("Hello World!", hello.getText().trim());
    }

    // 4) invisibilityOfElementLocated (صبر تا spinner/loader ناپدید شود)
    @Test @Order(4)
    void wait_invisibility_loader() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");
        click(By.cssSelector("#start button"));

        // ابتدا loader هست، بعد غیب می‌شود
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.id("loading")));

        Assertions.assertEquals("Hello World!", v(By.cssSelector("#finish h4")).getText().trim());
    }

    // 5) textToBePresentInElementLocated
    @Test @Order(5)
    void wait_text_present() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");
        click(By.cssSelector("#start button"));
        wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector("#finish h4"), "Hello World!"));
        Assertions.assertTrue(v(By.cssSelector("#finish h4")).getText().contains("Hello World!"));
    }

    // 6) urlContains
    @Test @Order(6)
    void wait_url_contains() {
        driver.get("https://the-internet.herokuapp.com/");
        click(By.linkText("Form Authentication"));
        wait.until(ExpectedConditions.urlContains("/login"));
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }

    // 7) titleContains
    @Test @Order(7)
    void wait_title_contains() {
        driver.get("https://the-internet.herokuapp.com/");
        wait.until(ExpectedConditions.titleContains("The Internet"));
        Assertions.assertTrue(driver.getTitle().contains("The Internet"));
    }

    // 8) numberOfWindowsToBe
    @Test @Order(8)
    void wait_number_of_windows() {
        driver.get("https://the-internet.herokuapp.com/windows");
        String main = driver.getWindowHandle();
        click(By.linkText("Click Here"));

        wait.until(ExpectedConditions.numberOfWindowsToBe(2));

        for (String h : driver.getWindowHandles()) {
            if (!h.equals(main)) driver.switchTo().window(h);
        }
        Assertions.assertTrue(v(By.tagName("h3")).getText().contains("New Window"));
    }

    // 9) frameToBeAvailableAndSwitchToIt
    @Test @Order(9)
    void wait_frame_available() {
        driver.get("https://the-internet.herokuapp.com/iframe");
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("mce_0_ifr")));
        WebElement body = v(By.id("tinymce"));
        body.clear();
        body.sendKeys("Inside iframe");
        Assertions.assertTrue(body.getText().contains("Inside iframe"));
        driver.switchTo().defaultContent();
    }

    // 10) alertIsPresent
    @Test @Order(10)
    void wait_alert_present() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");
        click(By.xpath("//button[normalize-space()='Click for JS Alert']"));
        Alert a = wait.until(ExpectedConditions.alertIsPresent());
        a.accept();
        Assertions.assertTrue(v(By.id("result")).getText().contains("successfully clicked"));
    }

    // 11) elementToBeSelected (checkbox/radio)
    @Test @Order(11)
    void wait_element_selected() {
        driver.get("https://the-internet.herokuapp.com/checkboxes");
        WebElement second = v(By.cssSelector("#checkboxes input:nth-of-type(2)"));
        if (!second.isSelected()) second.click();
        wait.until(ExpectedConditions.elementToBeSelected(second));
        Assertions.assertTrue(second.isSelected());
    }

    // 12) stalenessOf (المان قدیمی stale شود)
    @Test @Order(12)
    void wait_staleness_of_old_element() {
        driver.get("https://the-internet.herokuapp.com/dynamic_content");
        WebElement firstRow = v(By.cssSelector("#content .row"));

        driver.navigate().refresh();
        wait.until(ExpectedConditions.stalenessOf(firstRow)); // ردیف قدیمی منقضی شد
        Assertions.assertTrue(v(By.cssSelector("#content .row")).isDisplayed());
    }

    // 13) presence + visibility chain (محدودسازی scope)
    @Test @Order(13)
    void wait_scope_chain() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement form = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector("#content form")));
        WebElement u = wait.until(ExpectedConditions.visibilityOf(form.findElement(By.id("username"))));
        u.sendKeys("tomsmith");
        Assertions.assertEquals("tomsmith", u.getAttribute("value"));
    }

    // 14) wait for list size > 0 (custom condition)
    @Test @Order(14)
    void wait_custom_list_size() {
        driver.get("https://the-internet.herokuapp.com/");
        wait.until(d -> d.findElements(By.cssSelector("#content ul li a")).size() > 30);
        List<WebElement> links = driver.findElements(By.cssSelector("#content ul li a"));
        Assertions.assertTrue(links.size() > 30);
    }

    // 15) wait attribute to contain value (مثل class که تغییر می‌کند)
    @Test @Order(15)
    void wait_attribute_contains() {
        driver.get("https://the-internet.herokuapp.com/dynamic_controls");
        WebElement btn = v(By.cssSelector("#input-example button"));
        btn.click(); // Enable

        WebElement input = driver.findElement(By.cssSelector("#input-example input[type='text']"));
        wait.until(ExpectedConditions.attributeToBe(input, "disabled", null)); // وقتی enabled می‌شود attribute disabled حذف می‌شود
        wait.until(ExpectedConditions.elementToBeClickable(input)).sendKeys("ok");
        Assertions.assertEquals("ok", input.getAttribute("value"));
    }

    // 16) wait until element is invisible (modal close)
    @Test @Order(16)
    void wait_modal_disappears() {
        driver.get("https://the-internet.herokuapp.com/entry_ad");
        // modal ممکن است با تاخیر بیاید
        By modal = By.cssSelector(".modal");
        wait.until(ExpectedConditions.visibilityOfElementLocated(modal));

        click(By.cssSelector(".modal-footer p")); // Close
        wait.until(ExpectedConditions.invisibilityOfElementLocated(modal));

        Assertions.assertTrue(v(By.cssSelector("h3")).getText().toLowerCase().contains("entry ad"));
    }

    // 17) FluentWait: ignore stale + polling (سناریوی SPA-like)
    @Test @Order(17)
    void fluent_wait_ignore_stale() {
        driver.get("https://the-internet.herokuapp.com/dynamic_content");

        Wait<WebDriver> fluent = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(12))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(StaleElementReferenceException.class)
                .ignoring(NoSuchElementException.class);

        WebElement row = fluent.until(d -> d.findElement(By.cssSelector("#content .row")));
        Assertions.assertTrue(row.isDisplayed());
    }

    // 18) Wait for JS readyState = complete (custom, خیلی کاربردی)
    @Test @Order(18)
    void wait_document_ready_state() {
        driver.get("https://demoqa.com/text-box");

        wait.until(d -> ((JavascriptExecutor) d)
                .executeScript("return document.readyState").equals("complete"));

        WebElement name = v(By.id("userName"));
        name.sendKeys("Jamal");
        Assertions.assertEquals("Jamal", name.getAttribute("value"));
    }

    // 19) Wait for element to be clickable then JS click (overlay-resilient)
    @Test @Order(19)
    void wait_clickable_then_js_click() {
        driver.get("https://demoqa.com/text-box");
        WebElement submit = v(By.id("submit"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", submit);

        wait.until(ExpectedConditions.elementToBeClickable(submit));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", submit);

        // output ممکن است خالی باشد چون فیلدها خالی‌اند؛ اما کلیک انجام شد و صفحه سالم است
        Assertions.assertTrue(v(By.cssSelector(".text-box")).isDisplayed());
    }

    // 20) Wait for URL + then find elements (end-to-end login)
    @Test @Order(20)
    void wait_end_to_end_login_then_badge() {
        driver.get("https://www.saucedemo.com/");
        v(By.name("user-name")).sendKeys("standard_user");
        v(By.name("password")).sendKeys("secret_sauce");
        click(By.name("login-button"));

        wait.until(ExpectedConditions.urlContains("inventory"));

        // add first item, then wait badge appears
        click(By.cssSelector("button.btn_inventory"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".shopping_cart_badge")));

        Assertions.assertEquals("1", v(By.cssSelector(".shopping_cart_badge")).getText().trim());
    }
}
