package com.tricentis.bdd.context;

import com.tricentis.pages.QuotePage;
import org.openqa.selenium.WebDriver;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private QuotePage quote;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public QuotePage quote() {
        if (quote == null) {
            throw new IllegalStateException("The insurance form has not been opened in this scenario.");
        }
        return quote;
    }

    public void setQuote(QuotePage quote) {
        this.quote = quote;
    }
}
