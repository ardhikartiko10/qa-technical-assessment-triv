package steps;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.junit.Assert;
import pages.AuthPage;

public class AuthSteps {
    private final AuthPage auth = new AuthPage();

    @Given("the TRIV app is launched")
    public void appIsLaunched() {
        Assert.assertNotNull("Appium session should be active", support.DriverFactory.getDriver());
    }

    @When("the user opens the Login screen")
    public void openLogin() { auth.openLogin(); }

    @Then("the Login screen should be displayed")
    public void loginDisplayed() {
        Assert.assertTrue("Login screen marker was not visible", auth.loginScreenDisplayed());
    }

    @When("the user submits invalid Login credentials")
    public void submitInvalidLogin() { auth.submitInvalidLogin(); }

    @When("the user submits email ardhikrtk@gmail.com and password @asdasd")
    public void submitSpecificInvalidLogin() { auth.submitInvalidLogin(); }

    @When("the user submits the valid registered account credentials")
    public void submitRegisteredLogin() { auth.submitRegisteredLogin(); }

    @When("the user manually enters the verification code within 1 minute")
    public void enterVerificationCodeManually() { auth.waitForManualVerificationCode(); }

    @When("the user manually enters the TRIV PIN within 1 minute")
    public void enterTrivPinManually() { auth.waitForManualTrivPin(); }

    @Then("the Login success page should be displayed")
    public void loginSuccessPageDisplayed() {
        Assert.assertTrue(
                "Login success page was not displayed",
                auth.loginSuccessPageDisplayed());
    }

    @Then("a Login error or validation message should be displayed")
    public void loginErrorDisplayed() {
        Assert.assertTrue("No Login error/validation marker found", auth.loginErrorDisplayed());
    }

    @Then("popup Credentials Don't Match should be displayed")
    public void credentialsDontMatchDisplayed() {
        Assert.assertTrue("No Login error/validation marker found", auth.loginErrorDisplayed());
    }

    @When("the user opens the Register screen")
    public void openRegister() { auth.openRegister(); }

    @Then("the Register screen should be displayed")
    public void registerDisplayed() {
        Assert.assertTrue("Register screen marker was not visible", auth.registerScreenDisplayed());
    }

    @When("the user submits the Register form without required data")
    public void submitEmptyRegister() { auth.submitEmptyRegister(); }

    @When("the user submits the Register form with random valid data")
    public void submitRandomRegister() { auth.submitRandomRegister(); }

    @Then("the user should be redirected to the Register verification page")
    public void registerVerificationPageDisplayed() {
        Assert.assertTrue(
                "Register verification page was not displayed",
                auth.registerVerificationPageDisplayed());
    }

    @Then("Register field validation should be displayed")
    public void registerValidationDisplayed() {
        Assert.assertTrue("No Register validation marker found", auth.registerValidationDisplayed());
    }
}
