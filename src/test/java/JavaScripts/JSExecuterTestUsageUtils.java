package JavaScripts;




import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import utils.BaseTest;

import java.util.Map;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class JSExecuterTestUsageUtils extends BaseTest {

    // 1) readyState
    @Test @Order(1)
    void ex01_readyState() {
        driver.get("https://the-internet.herokuapp.com/");
        String state = js.readyState();
        Assertions.assertTrue(state.equals("complete") || state.equals("interactive"));
    }

    // 2) title
    @Test @Order(2)
    void ex02_title() {
        driver.get("https://the-internet.herokuapp.com/");
        Assertions.assertTrue(js.title().contains("The Internet"));
    }

    // 3) url
    @Test @Order(3)
    void ex03_url() {
        driver.get("https://the-internet.herokuapp.com/");
        Assertions.assertTrue(js.url().contains("the-internet.herokuapp.com"));
    }

    // 4) scroll bottom
    @Test @Order(4)
    void ex04_scroll_bottom() {
        driver.get("https://the-internet.herokuapp.com/large");
        js.scrollToBottom();
        Assertions.assertTrue(js.scrollY() > 0);
    }

    // 5) scrollBy
    @Test @Order(5)
    void ex05_scroll_by() {
        driver.get("https://the-internet.herokuapp.com/large");
        js.scrollBy(0, 600);
        Assertions.assertTrue(js.scrollY() >= 600);
    }

    // 6) scrollIntoView + highlight
    @Test @Order(6)
    void ex06_scroll_and_highlight() {
        driver.get("https://demoqa.com/text-box");
        WebElement submit = waits.visible(By.id("submit"));
        js.scrollIntoView(submit);
        js.highlight(submit);
        Assertions.assertTrue(js.getAttr(submit, "id").equals("submit"));
    }

    // 7) js click
    @Test @Order(7)
    void ex07_js_click() {
        driver.get("https://demoqa.com/text-box");
        waits.visible(By.id("userName")).sendKeys("Jamal");
        WebElement submit = waits.visible(By.id("submit"));
        js.scrollIntoView(submit);
        js.click(submit);
        Assertions.assertTrue(waits.visible(By.cssSelector(".text-box")).isDisplayed());
    }

    // 8) set value + input event
    @Test @Order(8)
    void ex08_set_value_input_event() {
        driver.get("https://demoqa.com/text-box");
        WebElement email = waits.visible(By.id("userEmail"));
        js.setValueInputEvent(email, "jamal@example.com");
        Assertions.assertEquals("jamal@example.com", email.getAttribute("value"));
    }

    // 9) click via querySelector
    @Test @Order(9)
    void ex09_click_css_selector() {
        driver.get("https://the-internet.herokuapp.com/");
        js.clickCss("a[href='/login']");
        waits.urlContains("/login");
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/login"));
    }

    // 10) exists check (no exception)
    @Test @Order(10)
    void ex10_exists_css() {
        driver.get("https://the-internet.herokuapp.com/login");
        Assertions.assertTrue(js.existsCss("#username"));
    }

    // 11) get attribute
    @Test @Order(11)
    void ex11_get_attr() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = waits.visible(By.id("username"));
        Assertions.assertEquals("text", js.getAttr(user, "type"));
    }

    // 12) set attribute
    @Test @Order(12)
    void ex12_set_attr() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = waits.visible(By.id("username"));
        js.setAttr(user, "data-test", "user-field");
        Assertions.assertEquals("user-field", js.getAttr(user, "data-test"));
    }

    // 13) remove attribute
    @Test @Order(13)
    void ex13_remove_attr() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = waits.visible(By.id("username"));
        js.setAttr(user, "data-temp", "x");
        js.removeAttr(user, "data-temp");
        Assertions.assertNull(js.getAttr(user, "data-temp"));
    }

    // 14) bounding rect
    @Test @Order(14)
    void ex14_rect() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement pass = waits.visible(By.id("password"));
        Map<String, Number> r = js.rect(pass);
        Assertions.assertTrue(r.get("w").doubleValue() > 0);
        Assertions.assertTrue(r.get("h").doubleValue() > 0);
    }

    // 15) focus
    @Test @Order(15)
    void ex15_focus() {
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement user = waits.visible(By.id("username"));
        js.focus(user);
        Assertions.assertEquals(user, driver.switchTo().activeElement());
    }

    // 16) set value + change event
    @Test @Order(16)
    void ex16_set_value_change_event() {
        driver.get("https://demoqa.com/text-box");
        WebElement name = waits.visible(By.id("userName"));
        js.setValueChangeEvent(name, "ChangedName");
        Assertions.assertEquals("ChangedName", name.getAttribute("value"));
    }

    // 17) localStorage set/get
    @Test @Order(17)
    void ex17_local_storage() {
        driver.get("https://the-internet.herokuapp.com/");
        js.localSet("token", "abc123");
        Assertions.assertEquals("abc123", js.localGet("token"));
    }

    // 18) sessionStorage set/get
    @Test @Order(18)
    void ex18_session_storage() {
        driver.get("https://the-internet.herokuapp.com/");
        js.sessionSet("sid", "s-999");
        Assertions.assertEquals("s-999", js.sessionGet("sid"));
    }

    // 19) remove overlay if exists (demoqa)
    @Test @Order(19)
    void ex19_remove_overlay_if_exists() {
        driver.get("https://demoqa.com/text-box");
        js.removeIfExistsCss("#adplus-anchor"); // اگر نبود مشکلی نیست
        Assertions.assertTrue(waits.visible(By.id("userName")).isDisplayed());
    }

    // 20) end-to-end: JS set + JS click login (SauceDemo)
    @Test @Order(20)
    void ex20_saucedemo_js_login() {
        driver.get("https://www.saucedemo.com/");

        WebElement user = waits.visible(By.name("user-name"));
        WebElement pass = waits.visible(By.name("password"));
        WebElement login = waits.visible(By.name("login-button"));

        js.setValueInputEvent(user, "standard_user");
        js.setValueInputEvent(pass, "secret_sauce");
        js.click(login);

        waits.urlContains("inventory");
        Assertions.assertTrue(driver.getCurrentUrl().contains("inventory"));
    }
}
