@ui @smoke @regression
Feature: User authentication

  As a ShopFlow customer
  I want to sign in to my account and receive clear feedback on invalid credentials
  So that my account remains secure

  @smoke
  Scenario: Open login page
    Given I open the login page
    Then I should see the login form

  @regression @negative
  Scenario Outline: Invalid login credentials display error message
    Given I open the login page
    When I login with email "<email>" and password "<password>"
    Then I should see the login error "Your email or password is incorrect!"

    Examples:
      | email                          | password      |
      | invalid.user@shopflow.test     | WrongPass123! |
      | unknown.account@shopflow.test  | InvalidPwd99! |
