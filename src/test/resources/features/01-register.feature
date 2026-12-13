@register
Feature: TRIV Register

  Background:
    Given the TRIV app is launched

  @smoke @REG-001
  Scenario: Open Register screen
    When the user opens the Register screen
    Then the Register screen should be displayed

  @negative @REG-002
  Scenario: Validate empty Register form
    When the user opens the Register screen
    And the user submits the Register form without required data
    Then Register field validation should be displayed

  @positive @REG-003
  Scenario: Register account with valid random data
    When the user opens the Register screen
    And the user submits the Register form with random valid data
    Then the user should be redirected to the Register verification page
