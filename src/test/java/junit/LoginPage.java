package junit;



import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utils.ConstData;

public class LoginPage {
    private final WebDriver driver;

    private final By USER_NAME = By.id(ConstData.USER_NAME);
    private final By PASSWORD = By.id(ConstData.PASSWORD);
    private final By LOGIN_BTN = By.cssSelector("button[type='submit']");
    private final By FLASH = By.id("flash");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage open() {
        driver.get("https://the-internet.herokuapp.com/login");
        return this;
    }

    public LoginPage typeUsername(String u) {
        driver.findElement(USER_NAME).clear();
        driver.findElement(USER_NAME).sendKeys(u);
        return this;
    }

    public LoginPage typePassword(String p) {
        driver.findElement(PASSWORD).clear();
        driver.findElement(PASSWORD).sendKeys(p);
        return this;
    }

    public SecureAreaPage submitSuccess() {
        driver.findElement(LOGIN_BTN).click();
        return new SecureAreaPage(driver);
    }

    public LoginPage submitFail() {
        driver.findElement(LOGIN_BTN).click();
        return this;
    }

    public String flashMessage() {
        return driver.findElement(FLASH).getText();
    }
}
