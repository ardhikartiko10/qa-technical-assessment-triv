# Known Issues / Limitations

| Issue | Affected Scenario | Root Cause / Indication | Current Status | Evidence | Next Step |
|---|---|---|---|---|---|
| Valid-account login is blocked by the TRIV app | LOG-002 | The `login.userBlocked` popup appeared before the TRIV PIN step, so the login flow could not continue. | Blocked in the latest run | `TEST_REPORT.md` records LOG-002 as Blocked; screenshot: `reports/screenshots/Login_with_valid_registered_account.png`. | Restore/unblock the authorized test account, then rerun LOG-002 and complete verification/PIN. |
