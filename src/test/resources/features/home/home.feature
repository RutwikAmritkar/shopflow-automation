@ui @smoke @regression
Feature: Home page and newsletter

  As a visitor
  I want to browse the ShopFlow homepage and subscribe to updates
  So that I can discover products and receive promotions

  @smoke
  Scenario: Open homepage
    Given I open the ShopFlow homepage
    Then I should see the homepage

  @regression
  Scenario: Homepage logo is visible
    Given I open the ShopFlow homepage
    Then the homepage logo should be displayed

  @regression
  Scenario: Subscribe to newsletter from footer
    Given I open the ShopFlow homepage
    When I subscribe to the newsletter with a dynamic email
    Then I should see the subscription confirmation "You have been successfully subscribed!"
