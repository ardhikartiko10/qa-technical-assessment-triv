package support;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.TestCase;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestRunFinished;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestReportPlugin implements ConcurrentEventListener {
    private static final Pattern TEST_ID_PATTERN = Pattern.compile("^@?([A-Z]{3}-\\d{3})$");
    private final Map<String, TestCaseResult> results = new LinkedHashMap<>();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestCaseFinished.class, this::onTestCaseFinished);
        publisher.registerHandlerFor(TestRunFinished.class, this::onTestRunFinished);
    }

    private void onTestCaseFinished(TestCaseFinished event) {
        TestCase testCase = event.getTestCase();
        String name = testCase.getName();
        String status = event.getResult().getStatus().name();
        String id = getTestId(testCase);
        Throwable error = event.getResult().getError();
        String details;
        if ("LOG-002".equals(id) && ScenarioOutcome.isBlocked()) {
            status = "BLOCKED";
            details = ScenarioOutcome.blockedReason();
        } else {
            details = error == null
                    ? ""
                    : error.getClass().getSimpleName() + ": " + error.getMessage();
        }
        results.put(name, new TestCaseResult(id, name, status, details));
    }

    private void onTestRunFinished(TestRunFinished event) {
        try {
            writeReport();
        } catch (IOException e) {
            System.err.println("Could not update TEST_REPORT.md: " + e.getMessage());
        }
    }

    private void writeReport() throws IOException {
        Path report = Path.of("TEST_REPORT.md");
        Files.createDirectories(Path.of("reports", "screenshots"));

        int passed = 0;
        int failed = 0;
        int skipped = 0;
        int notRun = 0;
        int blocked = 0;

        StringBuilder table = new StringBuilder();
        table.append("| ID | Scenario | Status | Actual Result | Screenshot |\n");
        table.append("|---|---|---|---|---|\n");

        for (TestCaseResult result : results.values()) {
            String normalized = normalizeStatus(result.status);
            if ("Passed".equals(normalized)) passed++;
            else if ("Failed".equals(normalized)) failed++;
            else if ("Skipped".equals(normalized)) skipped++;
            else if ("Not Run".equals(normalized)) notRun++;
            else if ("Blocked".equals(normalized)) blocked++;

            String safeName = safeName(result.name);
            String screenshotPath = "reports/screenshots/" + safeName + ".png";
            Path screenshot = Path.of(screenshotPath);
            String screenshotLink = Files.exists(screenshot)
                    ? "[" + safeName + ".png](" + screenshotPath + ")"
                    : "Not captured";

            String actual = result.error.isBlank()
                    ? actualResult(normalized)
                    : singleLine(result.error);

            table.append("| ").append(result.id)
                    .append(" | ").append(result.name)
                    .append(" | ").append(normalized)
                    .append(" | ").append(actual)
                    .append(" | ").append(screenshotLink).append(" |\n");
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String content = "# TRIV Mobile Automation Test Report\n\n"
                + "## Run Summary\n\n"
                + "- **Updated:** " + timestamp + "\n"
                + "- **Total test cases:** " + results.size() + "\n"
                + "- **Passed:** " + passed + "\n"
                + "- **Failed:** " + failed + "\n"
                + "- **Skipped:** " + skipped + "\n"
                + "- **Not Run:** " + notRun + "\n"
                + "- **Blocked:** " + blocked + "\n"
                + "- **Platform:** Android Emulator\n"
                + "- **Automation:** Appium + UiAutomator2 + Cucumber + Maven\n\n"
                + "## Test Case Result\n\n"
                + table
                + "\n## Notes\n\n"
                + "- Results include scenarios executed in this Cucumber run; LOG-002 is marked Blocked when the `login.userBlocked` popup is observed.\n"
                + "- See `reports/cucumber.html` for the complete Cucumber report.\n"
                + "- Screenshot links refer to screenshots captured for each scenario in this run.\n";

        Files.writeString(report, content, StandardCharsets.UTF_8);
    }

    private String getTestId(TestCase testCase) {
        for (String tag : testCase.getTags()) {
            Matcher matcher = TEST_ID_PATTERN.matcher(tag);
            if (matcher.matches()) return matcher.group(1);
        }
        return "-";
    }

    private String safeName(String value) {
        return value.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    private String actualResult(String status) {
        return switch (status) {
            case "Passed" -> "All scenario steps passed.";
            case "Skipped" -> "Scenario was skipped by Cucumber.";
            case "Not Run" -> "Scenario did not run.";
            case "Blocked" -> "Scenario was blocked by the application.";
            default -> "Scenario failed without an exception message.";
        };
    }

    private String normalizeStatus(String cucumberStatus) {
        if ("PASSED".equalsIgnoreCase(cucumberStatus)) return "Passed";
        if ("SKIPPED".equalsIgnoreCase(cucumberStatus)) return "Skipped";
        if ("NOT_RUN".equalsIgnoreCase(cucumberStatus)) return "Not Run";
        if ("BLOCKED".equalsIgnoreCase(cucumberStatus)) return "Blocked";
        return "Failed";
    }

    private String singleLine(String value) {
        return value.replace("\r", " ").replace("\n", " ").replace("|", "\\|");
    }

    private record TestCaseResult(String id, String name, String status, String error) {
    }
}
