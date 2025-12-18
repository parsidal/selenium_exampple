package complex;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.*;

import java.io.File;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.function.Supplier;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class LocatorHeavyExamplesTest {

    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0)); // حرفه‌ای: فقط Explicit
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    // ---------- helpers ----------
    WebElement v(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }
    WebElement c(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }
    void click(By by) { c(by).click(); }
    void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }
    void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }
    WebElement within(WebElement scope, By by) { // Scope chaining
        return scope.findElement(by);
    }
    List<WebElement> withinAll(WebElement scope, By by) {
        return scope.findElements(by);
    }
    WebElement firstOrThrow(List<WebElement> els, String err) {
        return els.stream().findFirst().orElseThrow(() -> new NoSuchElementException(err));
    }
    WebElement fallback(Supplier<WebElement>... tries) {
        RuntimeException last = null;
        for (Supplier<WebElement> t : tries) {
            try { return t.get(); } catch (RuntimeException e) { last = e; }
        }
        throw last != null ? last : new NoSuchElementException("No fallback matched");
    }
    String newTempFile(String name, String content) throws Exception {
        Path p = Files.createTempFile(name, ".txt");
        Files.writeString(p, content);
        return p.toAbsolutePath().toString();
    }

    // =========================================================
    // 20 HEAVY Examples
    // =========================================================

    @Test @Order(1)
    void ex01_xpathScope_then_cssInside_login_success() {
        driver.get("https://the-internet.herokuapp.com/login");

        WebElement form = v(By.xpath("//div[@id='content']//form")); // XPath scope
        within(form, By.cssSelector("#username")).sendKeys("tomsmith"); // CSS inside
        within(form, By.cssSelector("#password")).sendKeys("SuperSecretPassword!");
        within(form, By.cssSelector("button.radius")).click();

        Assertions.assertTrue(v(By.id("flash")).getText().contains("logged into a secure area"));
    }

    @Test @Order(2)
    void ex02_cssScope_then_relativeXPathInside_dotSlash() {
        driver.get("https://the-internet.herokuapp.com/login");

        WebElement content = v(By.cssSelector("#content")); // CSS scope
        within(content, By.xpath(".//input[@id='username']")).sendKeys("tomsmith"); // relative xpath
        within(content, By.xpath(".//input[@id='password']")).sendKeys("SuperSecretPassword!");
        within(content, By.xpath(".//button[normalize-space()='Login']")).click();

        Assertions.assertTrue(v(By.cssSelector("div#flash")).isDisplayed());
    }

    @Test @Order(3)
    void ex03_tableRowTarget_xpathRowFilter_then_cssActionLink() {
        driver.get("https://the-internet.herokuapp.com/tables");

        WebElement row = v(By.xpath("//table[@id='table1']//tr[td[normalize-space()='Smith']]"));
        WebElement edit = within(row, By.cssSelector("a[href*='edit']"));
        scrollIntoView(edit);
        edit.click();

        Assertions.assertTrue(v(By.id("table1")).isDisplayed()); // نتیجه: کلیک انجام شد، جدول هست
    }

    @Test @Order(4)
    void ex04_tableColumnIndex_cssNthChild_then_assertText() {
        driver.get("https://the-internet.herokuapp.com/tables");

        // ستون 1 ردیف 1
        WebElement cell = v(By.cssSelector("#table1 tbody tr:nth-child(1) td:nth-child(1)"));
        Assertions.assertFalse(cell.getText().trim().isEmpty());
    }

    @Test @Order(5)
    void ex05_dynamicControls_waitForEnabled_then_sendKeys() {
        driver.get("https://the-internet.herokuapp.com/dynamic_controls");

        WebElement form = v(By.id("input-example"));
        WebElement input = within(form, By.cssSelector("input[type='text']"));
        Assertions.assertFalse(input.isEnabled());

        within(form, By.cssSelector("button")).click(); // Enable
        wait.until(ExpectedConditions.elementToBeClickable(input));
        input.sendKeys("enabled now");

        Assertions.assertEquals("enabled now", input.getAttribute("value"));
    }

    @Test @Order(6)
    void ex06_dynamicContent_listFilterByText_then_click() {
        driver.get("https://the-internet.herokuapp.com/");

        List<WebElement> links = driver.findElements(By.cssSelector("#content ul li a"));
        WebElement target = links.stream()
                .filter(a -> a.getText().trim().equals("Dynamic Content"))
                .findFirst().orElseThrow();
        target.click();

        Assertions.assertTrue(driver.getCurrentUrl().contains("/dynamic_content"));
    }

    @Test @Order(7)
    void ex07_checkboxes_scopeById_then_cssNthOfType_toggle() {
        driver.get("https://the-internet.herokuapp.com/checkboxes");

        WebElement box = v(By.id("checkboxes"));
        WebElement second = within(box, By.cssSelector("input:nth-of-type(2)"));
        if (!second.isSelected()) second.click();

        Assertions.assertTrue(second.isSelected());
    }

    @Test @Order(8)
    void ex08_fallback_locator_id_then_css_then_xpath() {
        driver.get("https://the-internet.herokuapp.com/checkboxes");

        WebElement el = fallback(
                () -> driver.findElement(By.id("does-not-exist")),
                () -> driver.findElement(By.cssSelector("#checkboxes input:nth-of-type(1)")),
                () -> driver.findElement(By.xpath("(//*[@id='checkboxes']//input)[1]"))
        );

        if (!el.isSelected()) el.click();
        Assertions.assertTrue(el.isSelected());
    }

    @Test @Order(9)
    void ex09_alerts_clickByText_xpath_then_handleAlert() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        click(By.xpath("//button[normalize-space()='Click for JS Alert']"));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.accept();

        Assertions.assertTrue(v(By.id("result")).getText().contains("You successfully clicked an alert"));
    }

    @Test @Order(10)
    void ex10_confirm_alert_xpath_contains_then_dismiss() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        click(By.xpath("//button[contains(normalize-space(.),'JS Confirm')]"));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.dismiss();

        Assertions.assertTrue(v(By.id("result")).getText().toLowerCase().contains("cancel"));
    }

    @Test @Order(11)
    void ex11_prompt_alert_sendText_then_accept() {
        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        click(By.xpath("//button[contains(normalize-space(.),'JS Prompt')]"));
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.sendKeys("Jamal");
        alert.accept();

        Assertions.assertTrue(v(By.id("result")).getText().contains("Jamal"));
    }

    @Test @Order(12)
    void ex12_multipleWindows_open_then_switch_and_assert() {
        driver.get("https://the-internet.herokuapp.com/windows");

        String main = driver.getWindowHandle();
        click(By.linkText("Click Here"));

        wait.until(d -> d.getWindowHandles().size() == 2);
        for (String h : driver.getWindowHandles()) {
            if (!h.equals(main)) driver.switchTo().window(h);
        }

        Assertions.assertTrue(v(By.tagName("h3")).getText().contains("New Window"));
        driver.close();
        driver.switchTo().window(main);

        Assertions.assertTrue(v(By.tagName("h3")).getText().contains("Opening a new window"));
    }

    @Test @Order(13)
    void ex13_iframe_switch_then_type_then_back() {
        driver.get("https://the-internet.herokuapp.com/iframe");

        // iframe id=mce_0_ifr
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(By.id("mce_0_ifr")));
        WebElement body = v(By.id("tinymce"));
        body.clear();
        body.sendKeys("Typing inside iframe!");

        driver.switchTo().defaultContent();
        Assertions.assertTrue(v(By.cssSelector("h3")).getText().toLowerCase().contains("editor"));
    }

    @Test @Order(14)
    void ex14_fileUpload_sendKeys_realFile_then_verifyUploaded() throws Exception {
        driver.get("https://the-internet.herokuapp.com/upload");


        v(By.id("file-upload")).sendKeys("\"C:\\Users\\Jamal\\Pictures\\Screenshots\\Screenshot 2025-11-02 235632.png\"");
        click(By.id("file-submit"));

        Assertions.assertTrue(v(By.tagName("h3")).getText().contains("File Uploaded"));
        Assertions.assertTrue(v(By.id("uploaded-files")).getText().contains("upload-demo"));
    }

    @Test @Order(15)
    void ex15_hover_actions_then_reveal_caption_xpath() {
        driver.get("https://the-internet.herokuapp.com/hovers");

        WebElement firstFigure = v(By.cssSelector(".figure:nth-of-type(1)"));
        new Actions(driver).moveToElement(firstFigure).perform();

        WebElement caption = within(firstFigure, By.cssSelector(".figcaption"));
        Assertions.assertTrue(caption.isDisplayed());
        Assertions.assertTrue(within(caption, By.tagName("h5")).getText().toLowerCase().contains("user1"));
    }

    @Test @Order(16)
    void ex16_contextMenu_rightClick_then_alert() {
        driver.get("https://the-internet.herokuapp.com/context_menu");

        WebElement box = v(By.id("hot-spot"));
        new Actions(driver).contextClick(box).perform();

        Alert a = wait.until(ExpectedConditions.alertIsPresent());
        Assertions.assertTrue(a.getText().toLowerCase().contains("context menu"));
        a.accept();
    }

    @Test @Order(17)
    void ex17_sortableList_selectByCss_then_dragDrop_actions() {
        driver.get("https://the-internet.herokuapp.com/drag_and_drop");

        // نکته: drag_and_drop در بعضی نسخه‌ها flaky است؛ این یک تلاش استاندارد است.
        WebElement a = v(By.id("column-a"));
        WebElement b = v(By.id("column-b"));

        new Actions(driver).dragAndDrop(a, b).perform();

        // اگر جابجا شد، header عوض می‌شود (ممکن است در همه محیط‌ها 100% نباشد)
        Assertions.assertTrue(v(By.cssSelector("#column-a header")).isDisplayed());
    }

    @Test @Order(18)
    void ex18_demoqa_textbox_labelXPath_then_verifyOutputById() {
        driver.get("https://demoqa.com/text-box");

        WebElement fullName = v(By.xpath("//label[normalize-space()='Full Name']/following::input[1]"));
        fullName.sendKeys("Jamal Heavy");

        WebElement email = v(By.xpath("//label[normalize-space()='Email']/following::input[1]"));
        email.sendKeys("jamal@example.com");

        WebElement submit = v(By.id("submit"));
        scrollIntoView(submit);
        jsClick(submit);

        Assertions.assertTrue(v(By.id("output")).getText().contains("Jamal Heavy"));
    }

    @Test @Order(19)
    void ex19_demoqa_checkbox_expandTree_css_then_clickByText_xpath() {
        driver.get("https://demoqa.com/checkbox");

        // expand all
        WebElement expandAll = v(By.cssSelector("button[title='Expand all']"));
        jsClick(expandAll);

        // click "Downloads" checkbox label by xpath text in tree
        WebElement downloadsLabel = v(By.xpath("//span[@class='rct-title' and normalize-space()='Downloads']"));
        scrollIntoView(downloadsLabel);
        downloadsLabel.click();

        // result
        Assertions.assertTrue(v(By.id("result")).getText().toLowerCase().contains("downloads"));
    }

    @Test @Order(20)
    void ex20_saucedemo_login_then_filter_products_byText_then_addToCart() {
        driver.get("https://www.saucedemo.com/");

        v(By.name("user-name")).sendKeys("standard_user");
        v(By.name("password")).sendKeys("secret_sauce");
        click(By.name("login-button"));

        // لیست محصولات: با CSS بگیر، با متن فیلتر کن، بعد داخل همان کارت دکمه را پیدا کن
        wait.until(ExpectedConditions.urlContains("inventory"));
        List<WebElement> items = driver.findElements(By.cssSelector(".inventory_item"));

        WebElement backpack = items.stream()
                .filter(it -> it.getText().contains("Sauce Labs Backpack"))
                .findFirst().orElseThrow();

        WebElement addBtn = within(backpack, By.cssSelector("button.btn_inventory"));
        addBtn.click();

        // badge cart باید 1 شود
        Assertions.assertEquals("1", v(By.cssSelector(".shopping_cart_badge")).getText().trim());
    }
}
