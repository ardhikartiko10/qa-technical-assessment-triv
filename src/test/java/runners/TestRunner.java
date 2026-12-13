package runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

@RunWith(Cucumber.class)
@CucumberOptions(
    features = {
        "src/test/resources/features/01-register.feature",
        "src/test/resources/features/02-login.feature"
    },
    glue = {"steps"},
    plugin = {"pretty", "html:reports/cucumber.html", "json:reports/cucumber.json", "support.TestReportPlugin"},
    monochrome = true,
    publish = false
)
public class TestRunner {}
