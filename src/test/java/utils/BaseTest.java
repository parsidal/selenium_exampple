package utils;


import io.github.bonigarcia.wdm.WebDriverManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

import java.time.Duration;

public abstract class BaseTest {

    protected WebDriver driver;
    protected Waits waits;
    protected JS js;
    @BeforeEach
    void baseSetup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // حرفه‌ای: implicit = 0
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(0));

        waits = new Waits(driver, Duration.ofSeconds(12));

        js = new JS(driver);
    }

    @AfterEach
    void baseTeardown() {
        if (driver != null) driver.quit();
    }
}
