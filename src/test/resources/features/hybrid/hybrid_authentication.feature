@hybrid @authentication
Feature: Hybrid authentication workflows

  @smoke @regression @positive
  Scenario: Authenticate through the UI using an API-provisioned customer
    Given a registered customer exists through the account API
    And the customer's credentials are accepted by the authentication API
    When the customer logs in through the web application
    Then the customer should be authenticated
    And the displayed customer identity should match the provisioned account

  @regression @negative
  Scenario: Reject authentication after account deletion through the API
    Given a registered customer exists through the account API
    And the account is successfully deleted through the API
    When the customer attempts to log in through the web application
    Then the authentication attempt should be rejected
    And the customer should remain unauthenticated
