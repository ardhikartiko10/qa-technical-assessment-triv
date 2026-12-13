@login
Feature: TRIV Login

  Background:
    Given the TRIV app is launched

  @smoke @LOG-001
  Scenario: Open Login screen
    When the user opens the Login screen
    Then the Login screen should be displayed

  @negative @LOG-003
  Scenario: Reject invalid Login credentials
    When the user opens the Login screen
    And the user submits email ardhikrtk@gmail.com and password @asdasd
    Then popup Credentials Don't Match should be displayed

  @positive @LOG-002
  Scenario: Login with valid registered account
    When the user opens the Login screen
    And the user submits the valid registered account credentials
    And the user manually enters the verification code within 1 minute
    And the user manually enters the TRIV PIN within 1 minute
    Then the Login success page should be displayed
