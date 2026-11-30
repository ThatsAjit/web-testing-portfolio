@transactions
Feature: Deposits, withdrawals and transaction history
  As a bank customer
  I want to deposit and withdraw money
  So that my balance and history stay correct

  Background:
    Given I am logged in as customer "Harry Potter"

  Scenario: Deposit increases the balance and shows a success message
    When I deposit 500
    Then I see the message "Deposit Successful"
    And the balance is 500

  Scenario: Withdrawal within the balance decreases it and shows a success message
    Given I deposit 500
    When I withdraw 200
    Then I see the message "Transaction successful"
    And the balance is 300

  Scenario: Withdrawal above the balance is rejected and the balance is unchanged
    Given I deposit 100
    When I withdraw 101
    Then I see the message "Transaction Failed. You can not withdraw amount more than the balance."
    And the balance is 100

  Scenario: Transactions list shows a credit and a debit in order
    Given I deposit 500
    And I withdraw 200
    When I open the transactions list
    Then the transactions list has 2 rows
    And transaction 1 is a "Credit" of 500
    And transaction 2 is a "Debit" of 200

  Scenario: Reset clears the transaction history
    Given I deposit 50
    And I open the transactions list
    And the transactions list has 1 rows
    When I reset the transactions
    Then the transactions list is empty

  Scenario: Deposits are tracked per account
    Given I deposit 300
    When I switch to account "1005"
    Then the balance is 0
    When I switch to account "1004"
    Then the balance is 300
