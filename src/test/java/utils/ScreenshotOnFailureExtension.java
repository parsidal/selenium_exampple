package utils;


import org.junit.jupiter.api.extension.*;
import org.openqa.selenium.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ScreenshotOnFailureExtension implements TestWatcher {

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        Object testInstance = context.getRequiredTestInstance();
        if (!(testInstance instanceof BaseTest bt)) return;

        try {
            WebDriver driver = bt.driver;
            if (driver == null) return;

            byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String name = context.getDisplayName()
                    .replaceAll("[^a-zA-Z0-9-_\\.]", "_");
            Path outDir = Paths.get("target", "screenshots");
            Files.createDirectories(outDir);

            Path out = outDir.resolve(name + "_" + ts + ".png");
            Files.write(out, png);
        } catch (Exception ignored) {
        }
    }
}
