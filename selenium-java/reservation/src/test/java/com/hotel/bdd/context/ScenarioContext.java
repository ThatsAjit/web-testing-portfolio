package com.hotel.bdd.context;

import com.hotel.pages.AdminPage;
import com.hotel.pages.BookingPage;
import com.hotel.pages.HomePage;
import org.openqa.selenium.WebDriver;

import java.time.LocalDate;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private HomePage home;
    private BookingPage booking;
    private AdminPage admin;
    private LocalDate checkin;
    private LocalDate checkout;
    private String newRoomNumber;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public HomePage home() {
        return require(home, "The hotel site has not been opened in this scenario.");
    }

    public void setHome(HomePage home) {
        this.home = home;
    }

    public BookingPage booking() {
        return require(booking, "No booking page is open.");
    }

    public void setBooking(BookingPage booking) {
        this.booking = booking;
    }

    public AdminPage admin() {
        return require(admin, "The admin area is not open.");
    }

    public void setAdmin(AdminPage admin) {
        this.admin = admin;
    }

    public LocalDate checkin() {
        return require(checkin, "No stay dates have been chosen.");
    }

    public LocalDate checkout() {
        return checkout;
    }

    public void setStay(LocalDate checkin, LocalDate checkout) {
        this.checkin = checkin;
        this.checkout = checkout;
    }

    public String newRoomNumber() {
        return require(newRoomNumber, "No room has been created in this scenario.");
    }

    public void setNewRoomNumber(String newRoomNumber) {
        this.newRoomNumber = newRoomNumber;
    }

    private static <T> T require(T value, String message) {
        if (value == null) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}
