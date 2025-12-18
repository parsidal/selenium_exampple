package JavaScripts;



import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.Map;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class JSExecutorTest {

    WebDriver driver;
    WebDriverWait wait;
    JavascriptExecutor js;

    @BeforeEach
    void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0));
        wait = new WebDriverWait(driver, Duration.ofSeconds(12));
        js = (JavascriptExecutor) driver;
    }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }

    WebElement v(By by) { return wait.until(ExpectedConditions.visibilityOfElementLocated(by)); }
    WebElement c(By by) { return wait.until(ExpectedConditions.elementToBeClickable(by)); }

    // ---------- JS helpers ----------
    void jsClick(WebElement el) {
        js.executeScript("arguments[0].click();", el);
    }
    void scrollIntoView(WebElement el) {
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }
    void highlight(WebElement el) {
        js.executeScript("arguments[0].style.outline='3px solid red';", el);
    }

    // 1) document.readyState
    @Test @Order(1)
    void ex01_readyState_complete() {
        driver.get("https://the-internet.herokuapp.com/");
        String state = (String) js.executeScript("return document.readyState");
        Assertions.assertTrue(state.equals("complete") || state.equals("interactive"));
    }

    // 2) return document.title
    @Test @Order(2)
    void ex02_get_title() {
        driver.get("https://the-internet.herokuapp.com/");
        String title = (String) js.executeScript("return document.title");
        Assertions.assertTrue(title.contains("The Internet"));
    }

    // 3) return window.location.href
    @Test @Order(3)
    void ex03_get_url() {
        driver.get("https://the-internet.herokuapp.com/");
        String url = (String) js.executeScript("return window.location.href");
        Assertions.assertTrue(url.contains("the-internet.herokuapp.com"));
    }

    // 4) scrollTo bottom
    @Test @Order(4)
    void ex04_scroll_to_bottom() {
        driver.get("https://the-internet.herokuapp.com/large");
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
        Long y = (Long) js.executeScript("return window.pageYOffset;");
        Assertions.assertTrue(y > 0);
    }

    // 5) scrollBy
    @Test @Order(5)
    void ex05_scroll_by() {
        driver.get("https://the-internet.herokuapp.com/large");
        js.executeScript("window.scrollBy(0, 600);");
        Long y = (Long) js.executeScript("return window.pageYOffset;");
        Assertions.assertTrue(y >= 600);
    }

    // 6) scrollIntoView + highlight
    @Test @Order(6)
    void ex06_scroll_into_view_and_highlight() {
        driver.get("https://demoqa.com/text-box");
        WebElement submit = v(By.id("submit"));
        scrollIntoView(submit);
        highlight(submit);

        String outline = (String) js.executeScript("return arguments[0].style.outline;", submit);
        Assertions.assertTrue(outline.contains("solid"));
    }

    // 7) JS click (وقتی click معمولی گیر می‌کند)
    @Test @Order(7)
    void ex07_js_click_submit() {
        driver.get("https://demoqa.com/text-box");
        WebElement name = v(By.id("userName"));
        name.sendKeys("Jamal");

        WebElement submit = v(By.id("submit"));
        scrollIntoView(submit);
        jsClick(submit);

        // ممکنه خروجی بدون ایمیل/آدرس هم بیاد یا نیاد، ولی فرم و صفحه سالم است
        Assertions.assertTrue(v(By.cssSelector(".text-box")).isDisplayed());
    }

    // 8) set value + dispatch input event (برای React-like)
    @Test @Order(8)
    void ex08_set_value_with_input_event() {
        driver.get("https://demoqa.com/text-box");
        WebElement email = v(By.id("userEmail"));

        js.executeScript("""
            arguments[0].value = arguments[1];
            arguments[0].dispatchEvent(new Event('input', { bubbles: true }));
        """, email, "jamal@example.com");

        Assertions.assertEquals("jamal@example.com", email.getAttribute("value"));
    }

    // 9) click via querySelector (بدون WebElement)
    @Test @Order(9)
    void ex09_querySelector_click_link() {
        driver.get("https://the-internet.herokuapp.com/");
        js.executeScript("document.querySelector(\"a[href='/login']\").click();");
        wait.until(ExpectedConditions.urlContains("/login"));
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }

    // 10) check element exists (بدون exception)
    @Test @Order(10)
    void ex10_element_exists_boolean() {
        driver.get("https://the-internet.herokuapp.com/login");
        Boolean exists = (Boolean) js.executeScript("return document.querySelector('#username') !== null;");
        Assertions.assertTrue(exists);
    }

    // 11) get attribute via JS
    @Test @Order(11)
    void ex11_get_attribute() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = v(By.id("username"));

        String type = (String) js.executeScript("return arguments[0].getAttribute('type');", user);
        Assertions.assertEquals("text", type);
    }

    // 12) set attribute via JS
    @Test @Order(12)
    void ex12_set_attribute() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = v(By.id("username"));

        js.executeScript("arguments[0].setAttribute('data-test','user-field');", user);
        String val = (String) js.executeScript("return arguments[0].getAttribute('data-test');", user);
        Assertions.assertEquals("user-field", val);
    }

    // 13) remove attribute via JS
    @Test @Order(13)
    void ex13_remove_attribute() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = v(By.id("username"));

        js.executeScript("arguments[0].setAttribute('data-temp','x');", user);
        js.executeScript("arguments[0].removeAttribute('data-temp');", user);

        Object val = js.executeScript("return arguments[0].getAttribute('data-temp');", user);
        Assertions.assertNull(val);
    }

    // 14) getBoundingClientRect (موقعیت/اندازه واقعی)
    @Test @Order(14)
    void ex14_get_bounding_rect() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement pass = v(By.id("password"));

        @SuppressWarnings("unchecked")
        Map<String, Number> rect = (Map<String, Number>) js.executeScript("""
            const r = arguments[0].getBoundingClientRect();
            return {x:r.x, y:r.y, w:r.width, h:r.height};
        """, pass);

        Assertions.assertTrue(rect.get("w").doubleValue() > 0);
        Assertions.assertTrue(rect.get("h").doubleValue() > 0);
    }

    // 15) force focus on element
    @Test @Order(15)
    void ex15_focus_element() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = v(By.id("username"));

        js.executeScript("arguments[0].focus();", user);
        WebElement active = driver.switchTo().activeElement();
        Assertions.assertEquals(user, active);
    }

    // 16) set value + change event (برای سناریوهای onChange)
    @Test @Order(16)
    void ex16_set_value_with_change_event() {
        driver.get("https://demoqa.com/text-box");
        WebElement name = v(By.id("userName"));

        js.executeScript("""
            arguments[0].value = arguments[1];
            arguments[0].dispatchEvent(new Event('change', { bubbles: true }));
        """, name, "ChangedName");

        Assertions.assertEquals("ChangedName", name.getAttribute("value"));
    }

    // 17) localStorage set/get (خیلی واقعی برای اپ‌ها)
    @Test @Order(17)
    void ex17_localStorage_set_get() {
        driver.get("https://the-internet.herokuapp.com/");
        js.executeScript("localStorage.setItem('token','abc123');");
        String token = (String) js.executeScript("return localStorage.getItem('token');");
        Assertions.assertEquals("abc123", token);
    }

    // 18) sessionStorage set/get
    @Test @Order(18)
    void ex18_sessionStorage_set_get() {
        driver.get("https://the-internet.herokuapp.com/");
        js.executeScript("sessionStorage.setItem('sid','s-999');");
        String sid = (String) js.executeScript("return sessionStorage.getItem('sid');");
        Assertions.assertEquals("s-999", sid);
    }

    // 19) remove overlay if exists (DemoQA گاهی overlay می‌آورد)
    @Test @Order(19)
    void ex19_remove_overlay_if_exists() {
        driver.get("https://demoqa.com/text-box");

        // اگر چیزی با style fixed/fullscreen مزاحم بود، نمونه ساده: حذف هر عنصر با id=adplus-anchor (گاهی هست)
        js.executeScript("""
          const el = document.querySelector('#adplus-anchor');
          if (el) el.remove();
          return true;
        """);

        // صفحه باید همچنان کار کند
        Assertions.assertTrue(v(By.id("userName")).isDisplayed());
    }

    // 20) end-to-end: JS set + JS click login (SauceDemo)
    @Test @Order(20)
    void ex20_saucedemo_js_login_and_assert_inventory() {
        driver.get("https://www.saucedemo.com/");

        WebElement user = v(By.name("user-name"));
        WebElement pass = v(By.name("password"));
        WebElement login = v(By.name("login-button"));

        js.executeScript("""
            arguments[0].value = arguments[2];
            arguments[0].dispatchEvent(new Event('input', { bubbles: true }));
            arguments[1].value = arguments[3];
            arguments[1].dispatchEvent(new Event('input', { bubbles: true }));
        """, user, pass, "standard_user", "secret_sauce");

        jsClick(login);

        wait.until(ExpectedConditions.urlContains("inventory"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }
}
