package utils;


import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;

import java.time.Duration;
import java.util.List;

public class Waits {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final Duration timeout;

    public Waits(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.timeout = timeout;
        this.wait = new WebDriverWait(driver, timeout);
    }

    // ---------- Basic Explicit Waits ----------
    public WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public WebElement present(By by) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(by));
    }

    public WebElement clickable(By by) {
        return wait.until(ExpectedConditions.elementToBeClickable(by));
    }

    public boolean invisible(By by) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public Alert alert() {
        return wait.until(ExpectedConditions.alertIsPresent());
    }

    public void urlContains(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    public void titleContains(String part) {
        wait.until(ExpectedConditions.titleContains(part));
    }

    public void textPresent(By by, String text) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(by, text));
    }

    public void numberOfWindows(int n) {
        wait.until(ExpectedConditions.numberOfWindowsToBe(n));
    }

    public void frameAndSwitch(By by) {
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(by));
    }

    public void stalenessOf(WebElement element) {
        wait.until(ExpectedConditions.stalenessOf(element));
    }

    public void documentReady() {
        wait.until(d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }

    public void attributeToBe(WebElement el, String attr, String value) {
        wait.until(ExpectedConditions.attributeToBe(el, attr, value));
    }

    // ---------- Click helpers ----------
    public void click(By by) {
        clickable(by).click();
    }

    public void jsClick(By by) {
        WebElement el = present(by);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    public void scrollIntoView(By by) {
        WebElement el = present(by);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    // ---------- Custom waits ----------
    public List<WebElement> listSizeMoreThan(By by, int min) {
        wait.until(d -> d.findElements(by).size() > min);
        return driver.findElements(by);
    }

    public WebElement within(WebElement scope, By by) {
        // وقتی scope داریم، visibility روی همون scope کار می‌کنیم
        return wait.until(d -> {
            WebElement found = scope.findElement(by);
            return found.isDisplayed() ? found : null;
        });
    }

    // ---------- Fluent Wait (heavy pages / stale DOM) ----------
    public WebElement fluentFind(By by, Duration polling) {
        Wait<WebDriver> fw = new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(polling)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class);
        return fw.until(d -> d.findElement(by));
    }
}
