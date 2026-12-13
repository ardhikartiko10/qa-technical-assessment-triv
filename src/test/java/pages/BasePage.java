package pages;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import java.nio.file.Files;
import java.nio.file.Path;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.AppiumDriver;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.Dimension;
import java.util.Map;
import support.DriverFactory;

public class BasePage {
    protected AppiumDriver driver() { return DriverFactory.getDriver(); }
    protected WebDriverWait waitFor() { return new WebDriverWait(driver(), Duration.ofSeconds(15)); }

    protected WebElement waitForVisible(String spec) {
        return waitFor().until(ExpectedConditions.visibilityOfElementLocated(locator(spec)));
    }

    protected boolean waitForAny(String... specs) {
        try {
            return new WebDriverWait(driver(), Duration.ofSeconds(10), Duration.ofMillis(250)).until(activeDriver -> {
                for (String spec : specs) {
                    if (spec != null && !activeDriver.findElements(locator(spec)).isEmpty()) return true;
                }
                return false;
            });
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    protected By locator(String spec) {
        int split = spec.indexOf(':');
        if (split < 1) throw new IllegalArgumentException("Locator must use type:value, got: " + spec);
        String type = spec.substring(0, split).trim().toLowerCase();
        String value = spec.substring(split + 1).trim();
        return switch (type) {
            case "id" -> By.id(value);
            case "xpath" -> By.xpath(value);
            case "accessibility", "aid" -> AppiumBy.accessibilityId(value);
            case "text" -> AppiumBy.androidUIAutomator("new UiSelector().text(\"" + value.replace("\"", "\\\"") + "\")");
            case "contains" -> AppiumBy.androidUIAutomator("new UiSelector().textContains(\"" + value.replace("\"", "\\\"") + "\")");
            case "uiautomator", "android-uiautomator", "android uiautomator" ->
                    AppiumBy.androidUIAutomator(value);
            case "class-chain", "ios-class-chain", "class chain" -> By.xpath(value);
            case "class" -> By.className(value);
            default -> throw new IllegalArgumentException("Unsupported locator type: " + type);
        };
    }

    protected WebElement visible(String spec) {
        return waitForVisible(spec);
    }
    protected void click(String spec) {
        waitFor().until(ExpectedConditions.elementToBeClickable(locator(spec))).click();
    }
    protected void scrollToBottom() {
        driver().findElement(AppiumBy.androidUIAutomator(
                "new UiScrollable(new UiSelector().scrollable(true)).scrollToEnd(10)"));
    }

    protected void scrollToResource(String resourceId) {
        long deadline = System.currentTimeMillis() + 15000;
        while (System.currentTimeMillis() < deadline) {
            try {
                if (driver().findElements(By.id(resourceId)).stream().anyMatch(WebElement::isDisplayed)) return;
            } catch (Exception ignored) {
            }

            Dimension screen = driver().manage().window().getSize();
            int top = screen.getHeight() / 5;
            driver().executeScript("mobile: swipeGesture", Map.of(
                    "left", 0,
                    "top", top,
                    "width", screen.getWidth(),
                    "height", screen.getHeight() - top,
                    "direction", "up",
                    "percent", 0.75));
            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Scrolling was interrupted before finding: " + resourceId, e);
            }
        }

        throw new IllegalStateException("Resource not found after 15 seconds of scrolling: " + resourceId);
    }

    protected void type(String spec, String value) {
        WebElement element = visible(spec);
        element.clear();
        element.sendKeys(value);
    }
    protected boolean isVisible(String spec) {
        try {
            return driver().findElements(locator(spec)).stream().anyMatch(WebElement::isDisplayed);
        }
        catch (Exception e) { return false; }
    }

    protected boolean exists(String spec) {
        try { return !driver().findElements(locator(spec)).isEmpty(); }
        catch (Exception e) { return false; }
    }

    protected void activateApp() {
        ((AndroidDriver) driver()).activateApp("id.co.triv");
    }

    protected void captureScreen(String fileName) {
        try {
            byte[] image = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
            Path dir = Path.of("reports", "screenshots");
            Files.createDirectories(dir);
            Files.write(dir.resolve(fileName), image);
        } catch (Exception e) {
            System.err.println("Could not capture " + fileName + ": " + e.getMessage());
        }
    }

    protected void back() {
        driver().navigate().back();
    }

    protected void tapPoint(int x, int y) {
        driver().executeScript("mobile: clickGesture", Map.of("x", x, "y", y));
    }
}
