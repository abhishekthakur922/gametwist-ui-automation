@journey
Feature: Player account journey
  As a GameTwist player
  I want to register, log in and manage my personal settings
  So that my account stays secure and I decide which marketing e-mails I receive

  Background:
    Given the GameTwist home page is open

  @e2e @smoke
  Scenario: A new player registers, updates personal settings and logs out
    Given a new player has registered with all required details
    When the player logs in with their credentials
    Then the player is logged in
    When the player opens the user menu
    And the player opens Personal data from the user menu
    Then the personal data page shows the player's details
    When the player changes the security question
    Then the new security question is saved
    When the player changes the newsletter consent and confirms it
    Then the new newsletter consent is saved
    When the player logs out
    Then the player is logged out

  # Same journey for a pre-registered account. It needs no CAPTCHA, so it can run headless and in CI.
  # Skipped automatically unless EXISTING_PLAYER_USERNAME and EXISTING_PLAYER_PASSWORD are set.
  @existing-player @regression
  Scenario: An existing player updates personal settings and logs out
    Given an existing player account
    When the player logs in with their credentials
    Then the player is logged in
    When the player opens the user menu
    And the player opens Personal data from the user menu
    Then the personal data page shows the player's details
    When the player changes the security question
    Then the new security question is saved
    When the player changes the newsletter consent and confirms it
    Then the new newsletter consent is saved
    When the player logs out
    Then the player is logged out
