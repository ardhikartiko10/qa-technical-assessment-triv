# TRIV Android UI Automation — Part C

Starter project for the TRIV QA technical assessment. Stack: Java 17, Appium, UiAutomator2, Cucumber/Gherkin and Maven.

## Included scenarios
- LOG-001: Open Login screen
- LOG-003: Reject invalid Login credentials
- REG-001: Open Register screen
- REG-002: Validate empty Register form

These scenarios are starter implementations. **Do not report them as Passed until they have been executed against the actual TRIV Android app.** Real locators must be captured and entered in `src/test/resources/config.properties`.

## Prerequisites
- Java 17 (`JAVA_HOME` configured)
- Android SDK / ADB
- Appium server and UiAutomator2 driver
- Android emulator or USB-debugging-enabled Android device
- Maven 3.9+
- TRIV Android app installed on the device, or its APK file

## Device setup
1. Start the emulator.
2. Confirm `adb devices` shows a device with status `device`.
3. Start Appium in a separate terminal: `appium`.
4. Find the TRIV package/activity if using an already-installed app:
   - `adb shell pm list packages | grep -i triv`
   - Launch TRIV manually once, then inspect the current activity with `adb shell dumpsys activity activities | grep mResumedActivity`
5. Alternatively set `TRIV_APP` to the absolute path of the APK.

## Environment variables
For an installed app:
```bash
export TRIV_APP_PACKAGE="replace.with.actual.package"
export TRIV_APP_ACTIVITY="replace.with.actual.launcher.activity"
```

For an APK:
```bash
export TRIV_APP="/absolute/path/to/triv.apk"
```

Optional:
```bash
export APPIUM_SERVER_URL="http://127.0.0.1:4723"
export ANDROID_DEVICE_NAME="Android Emulator"
export TRIV_INVALID_EMAIL="invalid.qa@example.com"
export TRIV_INVALID_PASSWORD="WrongPassword123!"
```

## Configure locators
Use Appium Inspector to inspect Login and Register screens. Replace all `TODO` values in `src/test/resources/config.properties` with actual selectors. Prefer resource-id (`id:`) or accessibility id (`accessibility:`); use text or XPath only when necessary.

The screen marker should be a unique element visible on that screen. The error/validation marker must match the actual error message or field validation shown by the app.

## Run
```bash
mvn clean test
```

HTML report: `reports/cucumber.html`  
JSON report: `reports/cucumber.json`  
Failure screenshots: `reports/screenshots/`

## Assessment integrity
Record each scenario as Passed, Failed, or Blocked based on actual execution. If OTP, account verification, unavailable test credentials, app access, or device setup blocks a scenario, document the evidence and reason in `KNOWN_ISSUES.md`. Never mark a scenario Passed without a successful run.
