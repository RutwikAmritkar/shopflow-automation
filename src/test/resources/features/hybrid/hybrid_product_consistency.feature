@hybrid @products
Feature: Hybrid product and search consistency

  @regression @positive
  Scenario: Verify product information consistency between API and UI
    Given product "Blue Top" is retrieved through the products API
    When the customer opens the corresponding product in the web application
    Then the displayed product information should match the API product information

  @regression @positive
  Scenario: Verify supported product search consistency across UI and API
    Given product search results for "top" are retrieved through the search API
    When the customer searches for the same product term in the web application
    Then the supported search results should be consistent across both layers
