package steps;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import io.appium.java_client.AppiumDriver;
import support.DriverFactory;
import support.ScenarioOutcome;

public class Hooks {
    @Before
    public void startApp(Scenario scenario) throws IOException {
        Files.deleteIfExists(Path.of(
                "reports", "screenshots", safeName(scenario.getName()) + ".png"));
        ScenarioOutcome.reset();
        DriverFactory.start();
    }

    @After
    public void stopApp(Scenario scenario) {
        try {
            AppiumDriver driver = DriverFactory.getDriver();
            try {
                byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                String prefix = scenario.isFailed() ? "failure-" : "passed-";
                scenario.attach(image, "image/png", prefix + scenario.getName());
                Path dir = Path.of("reports", "screenshots");
                Files.createDirectories(dir);
                Files.write(dir.resolve(safeName(scenario.getName()) + ".png"), image);
            } catch (Exception e) {
                System.err.println("Could not capture screenshot: " + e.getMessage());
            }
        } catch (IllegalStateException | org.openqa.selenium.NoSuchSessionException ignored) {
            // Session startup or termination may already be handled by the Appium server.
        } finally {
            DriverFactory.stop();
        }
    }

    private String safeName(String value) {
        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }
}
