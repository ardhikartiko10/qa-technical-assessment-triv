package pages;

import java.time.Duration;
import java.util.UUID;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import support.Config;
import support.ScenarioOutcome;

public class AuthPage extends BasePage {
    private static String registeredEmail;
    private static String registeredPassword;

    public void openLogin() {
        activateApp();
        completeOnboarding();

        String walletMenu = Config.optional("home.walletMenu");
        if (walletMenu != null && exists(walletMenu)) {
            click(walletMenu);
        } else {
            tapPoint(990, 2250);
        }

        if (!waitForAny(Config.get("home.loginButton"), "text:Login", "text:Login Now")) {
            throw new IllegalStateException("Login entry point did not appear after opening Wallet");
        }
        if (exists(Config.get("home.loginButton"))) {
            click(Config.get("home.loginButton"));
            waitForRegistrationAccessPopup(Config.get("home.loginNowButton"));
        }

        String loginNowButton = Config.optional("home.loginNowButton");
        if (!exists(Config.get("login.screenMarker"))) {
            if (!waitForAny(loginNowButton, "text:Login Now", Config.get("login.screenMarker"))) {
                throw new IllegalStateException("Login Now button did not appear in the registration-access popup");
            }
            if (loginNowButton != null && exists(loginNowButton)) {
                click(loginNowButton);
            } else if (exists("text:Login Now")) {
                click("text:Login Now");
            }
        }

        visible(Config.get("login.screenMarker"));
        captureScreen("Open_Login_screen.png");
    }

    private void waitForRegistrationAccessPopup(String nextButton) {
        new WebDriverWait(driver(), Duration.ofSeconds(10)).until(ExpectedConditions.and(
                ExpectedConditions.visibilityOfElementLocated(locator(Config.get("home.popupRegistoAccess"))),
                ExpectedConditions.visibilityOfElementLocated(locator(nextButton))));
    }

    public void openRegister() {
        activateApp();
        completeOnboarding();
        String walletMenu = Config.optional("home.walletMenu");
        if (walletMenu != null && exists(walletMenu)) {
            click(walletMenu);
        } else {
            tapPoint(990, 2250);
        }

        if (!waitForAny(Config.get("home.loginButton"), "text:Login")) {
            throw new IllegalStateException("Login button did not appear on Wallet");
        }
        click(Config.get("home.loginButton"));
        waitForRegistrationAccessPopup(Config.get("home.registerButton"));
        click(Config.get("home.registerButton"));

        visible(Config.get("register.screenMarker"));
    }

    private void closeAuthScreen() {
        for (int i = 0; i < 3; i++) {
            boolean authScreen = exists("id:id.co.triv:id/btn_back")
                    || exists("text:Login")
                    || exists("text:Activate Your Account")
                    || exists("id:id.co.triv:id/toolbar_title")
                    || exists("id:id.co.triv:id/tb");
            if (!authScreen) break;
            if (exists("text:Login")) {
                tapPoint(95, 692);
            } else {
                tapPoint(80, 150);
            }
            try { Thread.sleep(1000); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
    }

    private void completeOnboarding() {
        if (!waitForAny("id:id.co.triv:id/btn_next", "text:Don't allow",
                Config.get("home.walletMenu"), Config.get("home.loginButton"))) {
            throw new IllegalStateException("App home screen or onboarding controls did not appear");
        }
        if (exists("id:id.co.triv:id/btn_next")) {
            tapPoint(540, 2208);
            if (!waitForAny("text:Don't allow", Config.get("home.walletMenu"), Config.get("home.loginButton"))) {
                throw new IllegalStateException("App did not leave the onboarding screen");
            }
        }
        if (exists("text:Don't allow")) {
            tapPoint(540, 1310);
            if (!waitForAny(Config.get("home.walletMenu"), Config.get("home.loginButton"))) {
                throw new IllegalStateException("Home screen did not appear after dismissing the permission prompt");
            }
        }
    }

    public boolean loginScreenDisplayed() {
        return isVisible(Config.get("login.screenMarker"));
    }

    public boolean registerScreenDisplayed() {
        return isVisible(Config.get("register.screenMarker"));
    }

    public void submitRegisteredLogin() {
        submitValidLogin("secardhikrtk@gmail.com", "Password123@");
    }

    public void submitValidLogin(String emailValue, String passwordValue) {
        String email = Config.optional("login.emailField");
        String password = Config.optional("login.passwordField");
        if (email != null) {
            waitForVisible(Config.get("login.emailField"));
            type(email, emailValue);
        }
        if (password != null) {
            waitForVisible(Config.get("login.passwordField"));
            type(password, passwordValue);
        }
        waitForVisible(Config.get("login.submitButton"));
        click(Config.get("login.submitButton"));
    }

    public void waitForManualVerificationCode() {
        waitForManualInput("verification code", 60);
    }

    public void waitForManualTrivPin() {
        if (ScenarioOutcome.isBlocked() || detectBlockedLogin()) return;
        waitForManualInput("PIN TRIV", 60);
    }

    private void waitForManualInput(String stepName, int timeoutSeconds) {
        System.out.println("ACTION REQUIRED: Please enter the " + stepName
                + " manually on the emulator. Waiting up to " + timeoutSeconds + " seconds...");

        long deadline = System.currentTimeMillis() + (timeoutSeconds * 1000L);
        while (System.currentTimeMillis() < deadline) {
            if (detectBlockedLogin()) return;
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Manual input wait was interrupted", e);
            }
        }

        System.out.println("Manual " + stepName + " timeout completed.");
    }

    private boolean detectBlockedLogin() {
        String blockedLocator = Config.optional("login.userBlocked");
        if (blockedLocator == null || !isVisible(blockedLocator)) return false;

        ScenarioOutcome.markBlocked("Login blocked: login.userBlocked popup appeared before TRIV PIN entry.");
        captureScreen("Login_with_valid_registered_account.png");
        System.out.println("Login is blocked by the application; skipping the TRIV PIN step.");
        return true;
    }

    public boolean loginSuccessPageDisplayed() {
        try {
            waitForVisible(Config.get("login.successLogin"));
            captureScreen("Login_with_valid_registered_account.png");
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            if (detectBlockedLogin()) return false;
            return false;
        }
    }

    public void submitInvalidLogin() {
        submitValidLogin("secardhikrtk@gmail.com", "@asdasd");
    }

    public boolean loginErrorDisplayed() {
        if (!waitForAny("text:Credentials Don't Match", Config.get("login.errorMarker"))) return false;
        if (exists("text:Credentials Don't Match")) {
            captureScreen("Reject_invalid_Login_credentials.png");
            return true;
        }

        boolean markerVisible = isVisible(Config.get("login.errorMarker"));
        if (markerVisible) captureScreen("Reject_invalid_Login_credentials.png");
        return markerVisible;
    }

    public void submitEmptyRegister() {
        scrollToBottom();
        click(Config.get("register.submitButton"));
    }

    public void submitRandomRegister() {
        String suffix = UUID.randomUUID().toString().substring(0, 8);

        registeredEmail = "qa." + suffix + "@example.com";
        registeredPassword = "Qa!" + suffix + "9";

        typeOptional("register.fieldFirstName", "QA" + suffix);
        typeOptional("register.fieldLastName", "Tester" + suffix);
        typeOptional("register.fieldEmail", registeredEmail);

        String password = registeredPassword;
        typeOptional("register.CreatePassword", password);
        typeOptional("register.ConfirmPassword", password);

        String occupationField = Config.optional("register.occupation");
        if (occupationField != null) {
            click(occupationField);
            String dropdownOption = Config.optional("register.dropdownOccupation");
            if (dropdownOption != null) click(dropdownOption);
        }

        String terms = Config.optional("register.checkboxTerms");
        if (terms != null) {
            scrollToBottom();
            click(terms);
        }

        scrollToBottom();
        click(Config.get("register.submitButton"));
    }

    private void typeOptional(String key, String value) {
        String locator = Config.optional(key);
        if (locator != null) type(locator, value);
    }

    public boolean registerValidationDisplayed() {
        String noticeOk = Config.optional("register.validationNoticeOk");
        if (noticeOk != null && waitForAny(noticeOk, Config.get("register.validationMarker"))
                && exists(noticeOk)) {
            click(noticeOk);
        }

        try {
            waitForVisible(Config.get("register.validationMarker"));
            captureScreen("Validate_empty_Register_form.png");
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public boolean registerVerificationPageDisplayed() {
        try {
            waitForVisible(Config.get("register.verificationAccount"));
            captureScreen("Register_account_with_valid_random_data.png");
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }
}
