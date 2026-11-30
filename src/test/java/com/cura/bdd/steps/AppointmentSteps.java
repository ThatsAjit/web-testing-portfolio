package com.cura.bdd.steps;

import com.cura.bdd.context.ScenarioContext;
import com.cura.pages.AppointmentPage;
import com.cura.pages.ConfirmationPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;
import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

public class AppointmentSteps {

    /** Maps the plain-English keys used in feature tables to the ids on the confirmation page. */
    static final Map<String, String> CONFIRMATION_IDS = Map.of(
            "facility", "facility",
            "readmission", "hospital_readmission",
            "program", "program",
            "visit date", "visit_date",
            "comment", "comment");

    private final ScenarioContext ctx;

    public AppointmentSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    /** Fills only the keys present in the table; everything else keeps the form's default. */
    @When("I book an appointment with:")
    public void iBookAnAppointmentWith(Map<String, String> form) {
        AppointmentPage page = ctx.appointment();
        if (form.containsKey("facility")) {
            page.selectFacility(form.get("facility"));
        }
        if (form.containsKey("readmission")) {
            page.setReadmission("Yes".equalsIgnoreCase(form.get("readmission")));
        }
        if (form.containsKey("program")) {
            page.selectProgram(form.get("program"));
        }
        if (form.containsKey("visit date")) {
            page.setVisitDate(form.get("visit date"));
        }
        if (form.containsKey("comment")) {
            page.setComment(form.get("comment"));
        }
        if (form.containsKey("visit date")) {
            ctx.setConfirmation(page.book());
        } else {
            page.clickBook();
        }
    }

    @When("I click Go to Homepage")
    public void iClickGoToHomepage() {
        ctx.setHome(ctx.confirmation().goToHomepage());
    }

    @Then("the facility dropdown lists:")
    public void theFacilityDropdownLists(List<String> expected) {
        assertEquals(ctx.appointment().facilities(), expected, "Facilities");
    }

    @Then("I see the appointment confirmation")
    public void iSeeTheAppointmentConfirmation() {
        assertTrue(ctx.confirmation().isDisplayed(), "Appointment Confirmation heading is shown");
    }

    @Then("the confirmation shows:")
    public void theConfirmationShows(Map<String, String> expected) {
        ConfirmationPage page = ctx.confirmation();
        expected.forEach((key, value) ->
                assertEquals(page.field(CONFIRMATION_IDS.get(key)), value == null ? "" : value, key));
    }

    @Then("I stay on the appointment form")
    public void iStayOnTheAppointmentForm() {
        assertTrue(ctx.appointment().isDisplayed(), "Appointment form still shown");
        assertFalse(new ConfirmationPage(ctx.driver()).isDisplayed(), "No confirmation shown");
    }
}
