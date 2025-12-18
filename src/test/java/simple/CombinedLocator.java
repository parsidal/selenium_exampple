package simple;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.time.Duration;

public class CombinedLocator {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeEach
    void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
    WebElement w(By by) { return wait.until(ExpectedConditions.visibilityOfElementLocated(by)); }
    void click(By by) { wait.until(ExpectedConditions.elementToBeClickable(by)).click(); }

    @AfterEach
    void tearDown() {
        if (driver != null) driver.quit();
    }
    @Test
    void combined_locators_10_examples() {
        // EX1) ID (container) + CSS (child)
        driver.get("https://the-internet.herokuapp.com/add_remove_elements/");
        WebElement content = w(By.id("content"));
        content.findElement(By.cssSelector("button[onclick='addElement()']")).click();
        Assertions.assertTrue(content.findElement(By.cssSelector("#elements button.added-manually")).isDisplayed());

        // EX2) CSS (container) + XPath (child)
        driver.get("https://the-internet.herokuapp.com/login");
        WebElement loginForm = w(By.cssSelector("#content form"));
        loginForm.findElement(By.xpath(".//input[@id='username']")).sendKeys("tomsmith");
        loginForm.findElement(By.xpath(".//input[@id='password']")).sendKeys("SuperSecretPassword!");
        loginForm.findElement(By.cssSelector("button.radius")).click();
        Assertions.assertTrue(w(By.id("flash")).getText().contains("logged into a secure area"));

        // EX3) XPath (find row) + CSS (find action link inside)
        driver.get("https://the-internet.herokuapp.com/tables");
        WebElement rowSmith = w(By.xpath("//table[@id='table1']//tr[td[normalize-space()='Smith']]"));
        rowSmith.findElement(By.cssSelector("a[href*='edit']")).click(); // click "edit" in that row
        // this demo doesn't navigate; but click is executed. Verify table is still there.
        Assertions.assertTrue(w(By.id("table1")).isDisplayed());

        // EX4) className (container) + linkText (inside)
        driver.get("https://the-internet.herokuapp.com/");
        WebElement exampleBlock = w(By.className("example"));
        exampleBlock.findElement(By.linkText("Form Authentication")).click();
        Assertions.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        // EX5) name + CSS attribute (more specific in same scope)
        driver.get("https://www.saucedemo.com/");
        WebElement user = w(By.name("user-name"));
        user.sendKeys("standard_user");
        // combine: locate password via CSS and login via name
        w(By.cssSelector("input[name='password']")).sendKeys("secret_sauce");
        click(By.name("login-button"));
        Assertions.assertTrue(driver.getCurrentUrl().contains("inventory"));

        // EX6) CSS list + filter by text + then click (List + condition)
        driver.get("https://the-internet.herokuapp.com/");
        List<WebElement> links = driver.findElements(By.cssSelector("#content ul li a"));
        WebElement dropdown = links.stream()
                .filter(a -> a.getText().trim().equals("Dropdown"))
                .findFirst()
                .orElseThrow();
        dropdown.click();
        Assertions.assertTrue(driver.getCurrentUrl().contains("/dropdown"));

        // EX7) XPath to label text + following input (hard) + then verify by id
        driver.get("https://demoqa.com/text-box");
        WebElement fullName = w(By.xpath("//label[normalize-space()='Full Name']/following::input[1]"));
        fullName.sendKeys("Combined Example");
        // verify by id
        Assertions.assertEquals("Combined Example", driver.findElement(By.id("userName")).getAttribute("value"));

        // EX8) ID container + findElements(className) + pick by index (multiple same class)
        driver.get("https://demoqa.com/buttons");
        WebElement wrapper = w(By.id("app")); // big container
        List<WebElement> btns = wrapper.findElements(By.className("btn"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", btns.get(0));
        btns.get(0).click(); // click something (depends DOM)
        Assertions.assertTrue(wrapper.isDisplayed());

        // EX9) Fallback: try ID, else CSS, else XPath (real-world resilient strategy)
        driver.get("https://the-internet.herokuapp.com/checkboxes");
        WebElement checkbox2;
        try {
            checkbox2 = driver.findElement(By.id("nonExistingId")); // intentionally wrong
        } catch (NoSuchElementException e) {
            try {
                checkbox2 = driver.findElement(By.cssSelector("#checkboxes input:nth-of-type(2)"));
            } catch (NoSuchElementException ex) {
                checkbox2 = driver.findElement(By.xpath("(//*[@id='checkboxes']//input)[2]"));
            }
        }
        if (!checkbox2.isSelected()) checkbox2.click();
        Assertions.assertTrue(checkbox2.isSelected());

        // EX10) Shadow-ish / overlay resistant click: CSS locate + JS click + verify (harder interaction)
        driver.get("https://the-internet.herokuapp.com/add_remove_elements/");
        WebElement add = w(By.cssSelector("button[onclick='addElement()']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", add);
        WebElement del = w(By.cssSelector("#elements button.added-manually"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", del);
        Assertions.assertEquals(0, driver.findElements(By.cssSelector("#elements button.added-manually")).size());
    }

}
