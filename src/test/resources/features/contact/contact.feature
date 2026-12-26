@ui @regression
Feature: Contact Us support form

  As a ShopFlow visitor
  I want to submit an inquiry with a file attachment
  So that customer support can assist me

  @regression
  Scenario: Submit Contact Us form with file attachment
    Given I open the Contact Us page
    When I submit a support inquiry with a generated attachment
    Then I should see the contact confirmation "Success! Your details have been submitted successfully."
