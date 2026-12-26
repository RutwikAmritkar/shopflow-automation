@hybrid @checkout
Feature: Hybrid API-provisioned end-to-end checkout

  @e2e @smoke @regression @positive
  Scenario: Complete a purchase using an API-provisioned customer
    Given a registered customer exists through the account API
    And product "Blue Top" is selected using the products API
    When the customer logs in through the web application
    And adds the selected product to the shopping cart
    And proceeds to hybrid checkout
    Then the cart and order summary should match the expected product details
    And the delivery and billing addresses should match the provisioned customer
    When the customer completes the simulated payment
    Then the hybrid order confirmation should be displayed
