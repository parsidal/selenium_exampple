package waiting;


import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.*;
import utils.BaseTest;
import utils.ScreenshotOnFailureExtension;

import java.time.Duration;
import java.util.List;

@ExtendWith(ScreenshotOnFailureExtension.class)
public class WaitsUsageUtils extends BaseTest {

    @Test
    void login_explicit_waits_clean() {
        driver.get("https://the-internet.herokuapp.com/login");
        waits.visible(By.id("username")).sendKeys("tomsmith");
        waits.visible(By.id("password")).sendKeys("SuperSecretPassword!");
        waits.click(By.cssSelector("button.radius"));

        Assertions.assertTrue(waits.visible(By.id("flash")).getText().contains("logged into"));
    }

    @Test
    void dynamic_loading_wait_loader_disappears() {
        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");
        waits.click(By.cssSelector("#start button"));
        waits.invisible(By.id("loading"));

        Assertions.assertEquals("Hello World!", waits.visible(By.cssSelector("#finish h4")).getText().trim());
    }

    @Test
    void iframe_wait_and_switch() {
        driver.get("https://the-internet.herokuapp.com/iframe");

        waits.frameAndSwitch(By.id("mce_0_ifr"));
        WebElement body = waits.visible(By.id("tinymce"));
        body.clear();
        body.sendKeys("inside iframe");

        driver.switchTo().defaultContent();
        Assertions.assertTrue(waits.visible(By.tagName("h3")).isDisplayed());
    }

    @Test
    void list_filter_custom_wait() {
        driver.get("https://the-internet.herokuapp.com/");

        List<WebElement> links = waits.listSizeMoreThan(By.cssSelector("#content ul li a"), 30);
        WebElement dropdown = links.stream().filter(a -> a.getText().trim().equals("Dropdown")).findFirst().orElseThrow();
        dropdown.click();

        waits.urlContains("/dropdown");
        Assertions.assertTrue(driver.getCurrentUrl().contains("/dropdown"));
    }

    @Test
    void fluent_wait_for_stale_pages() {
        driver.get("https://the-internet.herokuapp.com/dynamic_content");

        WebElement row = waits.fluentFind(By.cssSelector("#content .row"), Duration.ofMillis(250));
        Assertions.assertTrue(row.isDisplayed());
    }

    @Test
    void js_ready_state_wait() {
        driver.get("https://demoqa.com/text-box");
        waits.documentReady();
        waits.visible(By.id("userName")).sendKeys("Jamal");
        Assertions.assertEquals("Jamal", driver.findElement(By.id("userName")).getAttribute("value"));
    }
}
