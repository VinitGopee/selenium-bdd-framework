package com.example.steps;

import com.example.config.TestConfig;
import com.example.driver.DriverFactory;
import com.example.pages.GoogleHomePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class GoogleHomeSteps {

    private GoogleHomePage homePage;

    @Given("I open the Google home page")
    public void openHomePage() {
        homePage = new GoogleHomePage(DriverFactory.get()).open(TestConfig.baseUrl());
    }

    @When("I type {string} in the search box")
    public void typeInSearchBox(String text) {
        homePage.enterSearchText(text);
    }

    @Then("the page title should be {string}")
    public void verifyTitle(String expected) {
        assertEquals(homePage.title(), expected);
    }

    @Then("the URL should belong to the selected environment")
    public void verifyEnvironmentUrl() {
        assertTrue(homePage.currentUrl().startsWith(TestConfig.baseUrl()),
                "Expected URL to start with " + TestConfig.baseUrl() + " but was " + homePage.currentUrl());
    }

    @Then("the search box should be displayed")
    public void verifySearchBoxDisplayed() {
        assertTrue(homePage.isSearchBoxDisplayed(), "Search box is not displayed");
    }

    @Then("the search box should contain {string}")
    public void verifySearchBoxText(String expected) {
        assertEquals(homePage.searchText(), expected);
    }

    @Then("search suggestions should be displayed")
    public void verifySuggestions() {
        assertTrue(homePage.hasSuggestions(), "No search suggestions are displayed");
    }
}
