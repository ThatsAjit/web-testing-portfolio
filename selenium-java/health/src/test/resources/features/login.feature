@login
Feature: Patient login
  As a patient
  I want to log in to CURA Healthcare
  So that I can make appointments

  Scenario: Make Appointment without logging in redirects to the login page
    Given I open CURA Healthcare
    When I click Make Appointment
    Then I am on the login page
    And I see the login hint "Please login to make appointment."

  Scenario: Logging in with the demo account opens the appointment form
    Given I open CURA Healthcare
    And I click Make Appointment
    When I log in with the demo account
    Then I am on the appointment form

  Scenario: Logging in with wrong credentials shows an error
    Given I open CURA Healthcare
    And I click Make Appointment
    When I log in as "wrong user" with password "wrong password"
    Then I see the login error "Login failed! Please ensure the username and password are valid."
    And I am on the login page

  Scenario: Logout returns to the home page
    Given I am logged in with the demo account
    When I choose "Logout" from the menu
    Then I am on the home page
    And the menu offers "Login"
