@hybrid @account
Feature: Hybrid account lifecycle and cross-layer consistency

  @regression @registration @positive
  Scenario: Verify a customer registered through the UI using the account API
    Given unique customer registration data is available
    When the customer completes registration through the web application
    Then the account creation confirmation should be displayed
    And the account API should return the registered customer details
    And the returned account details should match the registration data

  @regression @positive
  Scenario: Verify updated customer information in the web application
    Given a registered customer exists through the account API
    And the customer's supported account information is updated through the API
    When the customer logs in through the web application
    Then the displayed customer information should reflect the supported updates

  @regression @positive
  Scenario: Verify UI account deletion through the account API
    Given a registered customer exists through the account API
    And the customer is authenticated in the web application
    When the customer deletes the account through the web application
    Then the account deletion confirmation should be displayed
    And the account API should confirm that the customer no longer exists
