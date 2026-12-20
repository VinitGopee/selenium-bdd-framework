package com.example.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class GoogleHomePage extends BasePage {

    private static final By SEARCH_BOX = By.name("q");
    private static final By SUGGESTIONS = By.cssSelector("ul[role='listbox'] li[role='presentation']");
    /** "Reject all" on the cookie dialog that Google shows in some countries. */
    private static final By REJECT_COOKIES = By.id("W0wltc");

    public GoogleHomePage(WebDriver driver) {
        super(driver);
    }

    public GoogleHomePage open(String baseUrl) {
        driver.get(baseUrl);
        List<WebElement> reject = driver.findElements(REJECT_COOKIES);
        if (!reject.isEmpty() && reject.get(0).isDisplayed()) {
            click(REJECT_COOKIES);
        }
        return this;
    }

    public boolean isSearchBoxDisplayed() {
        return visible(SEARCH_BOX).isDisplayed();
    }

    public void enterSearchText(String text) {
        type(SEARCH_BOX, text);
    }

    public String searchText() {
        return visible(SEARCH_BOX).getDomProperty("value");
    }

    public boolean hasSuggestions() {
        return visible(SUGGESTIONS).isDisplayed();
    }
}
