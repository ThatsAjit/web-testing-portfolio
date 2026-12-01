@e2e
Feature: New customer end to end
  As a bank
  I want a customer created by the manager to be able to transact
  So that onboarding works end to end

  Scenario: A customer created by the manager can log in, deposit and see the transaction
    Given I am logged in as the bank manager
    And I add a customer "Jane" "Doe" with post code "SW1A1AA"
    And I open a "Rupee" account for "Jane Doe"
    When I go to the home page
    And I log in as customer "Jane Doe"
    Then I see the welcome name "Jane Doe"
    And the account number is "1016"
    And the currency is "Rupee"
    And the balance is 0
    When I deposit 1000
    Then the balance is 1000
    When I open the transactions list
    Then the transactions list has 1 rows
    And transaction 1 is a "Credit" of 1000
