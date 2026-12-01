@manager
Feature: Bank manager
  As a bank manager
  I want to add customers, open accounts and manage the customer list
  So that customers can bank with us

  Background:
    Given I am logged in as the bank manager

  Scenario: Adding a customer shows a success alert with the new id
    When I add a customer "Test" "User" with post code "E12345"
    Then I see the alert "Customer added successfully with customer id :6"

  Scenario: Adding an existing customer is rejected as a duplicate
    When I add a customer "Harry" "Potter" with post code "E725JB"
    Then I see the alert "Please check the details. Customer may be duplicate."

  Scenario: Opening an account for a customer shows the new account number
    Given I add a customer "Test" "User" with post code "E12345"
    When I open a "Dollar" account for "Test User"
    Then I see the alert "Account created successfully with account Number :1016"

  Scenario: Customers list shows the seed customers with their accounts
    When I open the customers list
    Then the customers list has 5 rows
    And the customers list includes:
      | Harry | Potter | E725JB | 1004 1005 1006 |

  Scenario: Search filters the customers list
    Given I open the customers list
    When I search customers for "Harry"
    Then the customers list shows only "Harry Potter"

  Scenario: Deleting a customer removes the row
    Given I open the customers list
    When I delete the customer "Harry"
    Then the customers list has 4 rows
    And the customers list does not include "Harry Potter"
