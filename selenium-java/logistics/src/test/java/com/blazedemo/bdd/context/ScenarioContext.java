package com.blazedemo.bdd.context;

import com.blazedemo.pages.ConfirmationPage;
import com.blazedemo.pages.FlightsPage;
import com.blazedemo.pages.HomePage;
import com.blazedemo.pages.PurchasePage;
import org.openqa.selenium.WebDriver;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private HomePage home;
    private FlightsPage flights;
    private PurchasePage purchase;
    private ConfirmationPage confirmation;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public HomePage home() {
        return require(home, "The travel agency has not been opened in this scenario.");
    }

    public void setHome(HomePage home) {
        this.home = home;
    }

    public FlightsPage flights() {
        return require(flights, "No flight search has been made.");
    }

    public void setFlights(FlightsPage flights) {
        this.flights = flights;
    }

    public PurchasePage purchase() {
        return require(purchase, "No flight has been chosen.");
    }

    public void setPurchase(PurchasePage purchase) {
        this.purchase = purchase;
    }

    public ConfirmationPage confirmation() {
        return require(confirmation, "No purchase has been made.");
    }

    public void setConfirmation(ConfirmationPage confirmation) {
        this.confirmation = confirmation;
    }

    private static <T> T require(T value, String message) {
        if (value == null) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}
