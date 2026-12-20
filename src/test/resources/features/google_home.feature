@google
Feature: Google home page

  Background:
    Given I open the Google home page

  @smoke
  Scenario: Home page loads
    Then the page title should be "Google"
    And the URL should belong to the selected environment
    And the search box should be displayed

  @regression
  Scenario Outline: Search box accepts text - <text>
    When I type "<text>" in the search box
    Then the search box should contain "<text>"

    Examples:
      | text               |
      | Selenium WebDriver |
      | Cucumber Gherkin   |

  @regression
  Scenario: Suggestions appear while typing
    When I type "selenium" in the search box
    Then search suggestions should be displayed
