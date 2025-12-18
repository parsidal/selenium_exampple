package junit;


import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SecureAreaPage {
    private final WebDriver driver;

    private final By header = By.cssSelector("h2");
    private final By flash = By.id("flash");

    public SecureAreaPage(WebDriver driver) {
        this.driver = driver;
    }

    public String headerText() {
        return driver.findElement(header).getText();
    }

    public String flashMessage() {
        return driver.findElement(flash).getText();
    }
}
