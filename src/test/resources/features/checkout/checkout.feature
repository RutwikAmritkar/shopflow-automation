@ui @regression @e2e
Feature: End-to-end checkout

  As a registered ShopFlow customer
  I want to review my delivery address, place an order, and complete payment
  So that my purchase is confirmed

  @e2e
  Scenario: Registered user completes checkout with synthetic payment
    Given I register and remain logged in as a new customer
    When I add product "Blue Top" to the cart and proceed to checkout
    Then the checkout page should display my delivery and billing addresses
    When I submit the order with comment "Deliver between 9 AM and 5 PM" and synthetic payment
    Then the order confirmation should be displayed
    And I delete the registered user account cleanly
