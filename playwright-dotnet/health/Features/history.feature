@history
Feature: Appointment history
  As a logged-in patient
  I want to see my booked appointments
  So that I can check what I booked

  Background:
    Given I am logged in with the demo account

  Scenario: A fresh session has no appointment history
    When I choose "History" from the menu
    Then the history is empty

  Scenario: A booked appointment appears in the history
    Given I book an appointment with:
      | facility   | Seoul CURA Healthcare Center |
      | program    | None                         |
      | visit date | 05/02/2027                   |
      | comment    | Annual check                 |
    When I choose "History" from the menu
    Then the history has 1 appointments
    And history entry 1 shows:
      | visit date  | 05/02/2027                   |
      | facility    | Seoul CURA Healthcare Center |
      | readmission | No                           |
      | program     | None                         |
      | comment     | Annual check                 |

  Scenario: Several bookings are listed in order
    Given I book an appointment with:
      | visit date | 01/03/2027 |
    And I click Go to Homepage
    And I click Make Appointment
    And I book an appointment with:
      | facility   | Hongkong CURA Healthcare Center |
      | visit date | 02/03/2027                      |
    When I choose "History" from the menu
    Then the history has 2 appointments
    And history entry 1 shows:
      | visit date | 01/03/2027 |
    And history entry 2 shows:
      | visit date | 02/03/2027                      |
      | facility   | Hongkong CURA Healthcare Center |
