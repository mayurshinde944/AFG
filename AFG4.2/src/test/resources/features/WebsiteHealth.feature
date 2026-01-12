Feature: Website Health Validation
@BDD
  Scenario: Validate complete website health up to depth 2
    Given the website is launched
    Then I validate website health
