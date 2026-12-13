# TRIV Mobile Automation Test Report

## Run Summary

- **Updated:** 2026-12-13 11:29:01
- **Total test cases:** 6
- **Passed:** 5
- **Failed:** 0
- **Skipped:** 0
- **Not Run:** 0
- **Blocked:** 1
- **Platform:** Android Emulator
- **Automation:** Appium + UiAutomator2 + Cucumber + Maven

## Test Case Result

| ID | Scenario | Status | Actual Result | Screenshot |
|---|---|---|---|---|
| REG-001 | Open Register screen | Passed | All scenario steps passed. | [Open_Register_screen.png](reports/screenshots/Open_Register_screen.png) |
| REG-002 | Validate empty Register form | Passed | All scenario steps passed. | [Validate_empty_Register_form.png](reports/screenshots/Validate_empty_Register_form.png) |
| REG-003 | Register account with valid random data | Passed | All scenario steps passed. | [Register_account_with_valid_random_data.png](reports/screenshots/Register_account_with_valid_random_data.png) |
| LOG-001 | Open Login screen | Passed | All scenario steps passed. | [Open_Login_screen.png](reports/screenshots/Open_Login_screen.png) |
| LOG-003 | Reject invalid Login credentials | Passed | All scenario steps passed. | [Reject_invalid_Login_credentials.png](reports/screenshots/Reject_invalid_Login_credentials.png) |
| LOG-002 | Login with valid registered account | Blocked | Login blocked: login.userBlocked popup appeared before TRIV PIN entry. | [Login_with_valid_registered_account.png](reports/screenshots/Login_with_valid_registered_account.png) |

## Notes

- Results include scenarios executed in this Cucumber run; LOG-002 is marked Blocked when the `login.userBlocked` popup is observed.
- See `reports/cucumber.html` for the complete Cucumber report.
- Screenshot links refer to screenshots captured for each scenario in this run.
