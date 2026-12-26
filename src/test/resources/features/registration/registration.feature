@ui @regression
Feature: User registration

  As a new ShopFlow shopper
  I want to create an account and prevent duplicate registrations
  So that my profile and order history are uniquely associated with my email

  @e2e
  Scenario: Register a new user and delete account
    When I register a new dynamic user account
    Then I should be logged in as the newly registered user
    And I delete the registered user account cleanly

  @negative
  Scenario: Duplicate email registration is rejected
    Given a newly registered and logged-out user exists
    When I attempt to sign up again using the existing user's email
    Then I should see the signup error "Email Address already exist!"
    And I clean up the existing user account
