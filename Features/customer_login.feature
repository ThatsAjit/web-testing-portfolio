@customer
Feature: Customer login
  As a bank customer
  I want to log in by choosing my name
  So that I can see my accounts

  Scenario: Customer dropdown lists the five seed customers
    Given I open the bank
    When I choose Customer Login
    Then the customer dropdown lists:
      | Hermoine Granger   |
      | Harry Potter       |
      | Ron Weasly         |
      | Albus Dumbledore   |
      | Neville Longbottom |

  Scenario: Logging in shows the welcome name, first account, zero balance and currency
    Given I am logged in as customer "Harry Potter"
    Then I see the welcome name "Harry Potter"
    And the account number is "1004"
    And the balance is 0
    And the currency is "Dollar"
    And I am on the account page

  Scenario: Customer can switch between their accounts
    Given I am logged in as customer "Harry Potter"
    Then my accounts are "1004, 1005, 1006"
    When I switch to account "1005"
    Then the account number is "1005"
    And the currency is "Pound"

  Scenario: Logout returns to the customer login page
    Given I am logged in as customer "Harry Potter"
    When I log out
    Then I am on the customer login page
