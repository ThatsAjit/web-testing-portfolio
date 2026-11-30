package com.cura.bdd.context;

import com.cura.pages.AppointmentPage;
import com.cura.pages.ConfirmationPage;
import com.cura.pages.HistoryPage;
import com.cura.pages.HomePage;
import com.cura.pages.LoginPage;
import org.openqa.selenium.WebDriver;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private HomePage home;
    private LoginPage login;
    private AppointmentPage appointment;
    private ConfirmationPage confirmation;
    private HistoryPage history;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public HomePage home() {
        return require(home, "The home page has not been opened in this scenario.");
    }

    public void setHome(HomePage home) {
        this.home = home;
    }

    public LoginPage login() {
        return require(login, "The login page is not open.");
    }

    public void setLogin(LoginPage login) {
        this.login = login;
    }

    public AppointmentPage appointment() {
        return require(appointment, "The appointment form is not open.");
    }

    public void setAppointment(AppointmentPage appointment) {
        this.appointment = appointment;
    }

    public ConfirmationPage confirmation() {
        return require(confirmation, "No appointment confirmation is open.");
    }

    public void setConfirmation(ConfirmationPage confirmation) {
        this.confirmation = confirmation;
    }

    public HistoryPage history() {
        return require(history, "The history page is not open.");
    }

    public void setHistory(HistoryPage history) {
        this.history = history;
    }

    private static <T> T require(T value, String message) {
        if (value == null) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}
