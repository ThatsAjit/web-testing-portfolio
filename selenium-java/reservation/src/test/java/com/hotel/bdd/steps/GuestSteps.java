package com.hotel.bdd.steps;

import com.hotel.bdd.context.ScenarioContext;
import com.hotel.pages.BookingPage;
import com.hotel.pages.HomePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebElement;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class GuestSteps {

    private final ScenarioContext ctx;

    public GuestSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Given("I open the hotel site")
    public void iOpenTheHotelSite() {
        ctx.setHome(new HomePage(ctx.driver()).open());
    }

    /**
     * Picks a stay well in the future so it does not clash with other people using the shared demo:
     * the check-in moves with the clock between 120 and 270 days ahead.
     */
    @Given("I open the booking page of the first room for a stay of {int} nights")
    public void iOpenTheBookingPageOfTheFirstRoomForAStayOfNights(int nights) {
        LocalDate checkin = LocalDate.now().plusDays(120 + (System.currentTimeMillis() / 1000) % 150);
        LocalDate checkout = checkin.plusDays(nights);
        ctx.setStay(checkin, checkout);
        ctx.setBooking(ctx.home().openBooking(ctx.home().firstRoomId(), checkin.toString(), checkout.toString()));
    }

    @When("I click Reserve Now")
    public void iClickReserveNow() {
        ctx.booking().clickReserveNow();
    }

    @When("I enter the guest details:")
    public void iEnterTheGuestDetails(Map<String, String> form) {
        ctx.booking().fillGuestDetails(form);
    }

    @When("I confirm the reservation")
    public void iConfirmTheReservation() {
        ctx.booking().confirm();
    }

    @When("I cancel the reservation form")
    public void iCancelTheReservationForm() {
        ctx.booking().cancel();
    }

    @When("I send a message:")
    public void iSendAMessage(Map<String, String> form) {
        ctx.home().fillContactForm(form).submitContactForm();
    }

    @When("I submit the contact form empty")
    public void iSubmitTheContactFormEmpty() {
        ctx.home().submitContactForm();
    }

    @Then("at least {int} room is listed")
    public void atLeastRoomIsListed(int min) {
        assertTrue(ctx.home().roomCount() >= min, "Rooms listed: " + ctx.home().roomCount());
    }

    @Then("every room shows a price per night and a Book now link")
    public void everyRoomShowsAPricePerNightAndABookNowLink() {
        for (WebElement card : ctx.home().roomCards()) {
            assertTrue(ctx.home().cardHasPriceAndLink(card), "Card: " + card.getText());
        }
    }

    @Then("every Book now link includes check-in and check-out dates")
    public void everyBookNowLinkIncludesCheckInAndCheckOutDates() {
        for (String href : ctx.home().bookNowLinks()) {
            assertTrue(href.matches(".*checkin=\\d{4}-\\d{2}-\\d{2}.*checkout=\\d{4}-\\d{2}-\\d{2}.*"), href);
        }
    }

    @Then("the booking page shows the room name and description")
    public void theBookingPageShowsTheRoomNameAndDescription() {
        BookingPage page = ctx.booking();
        assertFalse(page.roomTitle().isBlank(), "Room title");
        assertTrue(page.hasDescription(), "Room Description section");
    }

    @Then("the price summary shows {int} nights")
    public void thePriceSummaryShowsNights(int nights) {
        assertTrue(ctx.booking().priceSummary().contains("x " + nights + " nights"), ctx.booking().priceSummary());
    }

    @Then("I see {string}")
    public void iSee(String text) {
        ctx.home().waitForText(text);
        assertTrue(ctx.home().pageContains(text), "Page contains: " + text);
    }

    @Then("the confirmation shows the chosen dates")
    public void theConfirmationShowsTheChosenDates() {
        String confirmation = ctx.booking().confirmationText();
        assertTrue(confirmation.contains(ctx.checkin().toString()), confirmation);
        assertTrue(confirmation.contains(ctx.checkout().toString()), confirmation);
    }

    @Then("the booking errors include:")
    public void theBookingErrorsInclude(List<String> expected) {
        List<String> errors = ctx.booking().errors();
        for (String e : expected) {
            assertTrue(errors.contains(e), e + " in " + errors);
        }
    }

    @Then("the contact errors include:")
    public void theContactErrorsInclude(List<String> expected) {
        List<String> errors = ctx.home().contactErrors();
        for (String e : expected) {
            assertTrue(errors.contains(e), e + " in " + errors);
        }
    }

    @Then("the guest details form is hidden")
    public void theGuestDetailsFormIsHidden() {
        assertFalse(ctx.booking().isGuestFormVisible(), "Guest form hidden");
    }

    @Then("the Reserve Now button is shown")
    public void theReserveNowButtonIsShown() {
        assertTrue(ctx.booking().isReserveNowVisible(), "Reserve Now shown");
    }
}
