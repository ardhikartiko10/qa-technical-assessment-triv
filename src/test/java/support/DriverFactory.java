package support;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.net.URL;
import java.time.Duration;

public final class DriverFactory {
    private static AppiumDriver driver;
    private DriverFactory() {}

    public static void start() {
        if (driver != null) return;
        try {
            String server = System.getProperty("appium.url",
                    System.getenv().getOrDefault("APPIUM_SERVER_URL", "http://127.0.0.1:4723"));
            UiAutomator2Options options = new UiAutomator2Options()
                    .setAutomationName("UiAutomator2")
                    .setDeviceName(System.getenv().getOrDefault("ANDROID_DEVICE_NAME", "Android Emulator"))
                    .setNewCommandTimeout(Duration.ofSeconds(120))
                    .setNoReset(true)
                    .autoGrantPermissions();

            options.setCapability("appium:forceAppLaunch", true);

            String app = System.getenv("TRIV_APP");
            if (app != null && !app.isBlank()) {
                options.setApp(app);
            } else {
                String appPackage = optional("TRIV_APP_PACKAGE", "id.co.triv");
                String appActivity = optional("TRIV_APP_ACTIVITY", "id.co.triv/.main.splash.SplashActivity");
                options.setAppPackage(appPackage).setAppActivity(appActivity);
            }

            driver = new AndroidDriver(new URL(server), options);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Appium session: " + e.getMessage(), e);
        }
    }

    private static String optional(String key, String fallback) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    public static AppiumDriver getDriver() {
        if (driver == null) throw new IllegalStateException("Appium driver is not initialized");
        return driver;
    }

    public static void stop() {
        AppiumDriver activeDriver = driver;
        if (activeDriver != null) {
            driver = null;
            try {
                activeDriver.quit();
            } catch (Exception ignored) {
                // Session may already be terminated by the Appium server.
            }
        }
    }
}
