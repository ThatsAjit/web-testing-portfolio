@appointment
Feature: Book an appointment
  As a logged-in patient
  I want to book an appointment at a facility
  So that I get a confirmation

  Background:
    Given I am logged in with the demo account

  Scenario: Facility dropdown lists the three centers
    Then the facility dropdown lists:
      | Tokyo CURA Healthcare Center    |
      | Hongkong CURA Healthcare Center |
      | Seoul CURA Healthcare Center    |

  Scenario: Booking with every field set shows a matching confirmation
    When I book an appointment with:
      | facility    | Hongkong CURA Healthcare Center |
      | readmission | Yes                             |
      | program     | Medicaid                        |
      | visit date  | 15/12/2026                      |
      | comment     | Follow-up visit                 |
    Then I see the appointment confirmation
    And the confirmation shows:
      | facility    | Hongkong CURA Healthcare Center |
      | readmission | Yes                             |
      | program     | Medicaid                        |
      | visit date  | 15/12/2026                      |
      | comment     | Follow-up visit                 |

  Scenario: Booking with only the required date keeps the defaults
    When I book an appointment with:
      | visit date | 20/01/2027 |
    Then I see the appointment confirmation
    And the confirmation shows:
      | facility    | Tokyo CURA Healthcare Center |
      | readmission | No                           |
      | program     | Medicare                     |
      | visit date  | 20/01/2027                   |
      | comment     |                              |

  Scenario: Visit date is required
    When I book an appointment with:
      | comment | No date given |
    Then I stay on the appointment form

  Scenario: Go to Homepage returns to the home page after booking
    Given I book an appointment with:
      | visit date | 20/01/2027 |
    When I click Go to Homepage
    Then I am on the home page
