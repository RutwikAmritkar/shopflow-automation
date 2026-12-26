@ui @regression
Feature: Products catalog and shopping cart

  As a shopper
  I want to search products, add items, and verify cart quantities and totals
  So that I can accurately manage my shopping basket

  @smoke
  Scenario: Add first product to cart
    Given I open the products listing
    When I add the first product to the cart
    Then the cart should have at least one item

  @regression
  Scenario: Search for an existing product
    Given I open the products listing
    When I search for product "Blue Top"
    Then the search results should contain "Blue Top"

  @regression @negative @boundary
  Scenario: Search for a non-existent product returns empty catalog
    Given I open the products listing
    When I search for product "NonExistentProductXYZ999"
    Then the search results should be empty

  @regression @boundary
  Scenario: Adding multiple units of a product calculates line-item total accurately
    Given I open the products listing
    When I open details for product "Blue Top" and add quantity 3 to the cart
    Then the cart item "Blue Top" should have quantity 3 and accurate line total
