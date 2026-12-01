package com.orangehrm.bdd.steps;

import com.orangehrm.bdd.context.ScenarioContext;
import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.PersonalDetailsPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class PimSteps {

    private final ScenarioContext ctx;

    public PimSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I add an employee with a unique name and id")
    public void iAddAnEmployeeWithAUniqueNameAndId() {
        String suffix = String.valueOf(System.currentTimeMillis() % 100000000L);
        String id = "BDD" + suffix.substring(Math.max(0, suffix.length() - 6));
        String firstName = "Bdd";
        String lastName = "Tester" + suffix;
        AddEmployeePage form = ctx.employees().clickAdd();
        form.setFirstName(firstName).setLastName(lastName).setEmployeeId(id);
        ctx.setPersonalDetails(form.save());
        ctx.rememberNewEmployee(id, firstName, lastName);
    }

    @When("I open the {string} tab")
    public void iOpenTheTab(String tab) {
        ctx.employees().openTab(tab);
        if ("Add Employee".equals(tab)) {
            ctx.setAddEmployee(new AddEmployeePage(ctx.driver()).waitForLoad());
        }
    }

    @When("I save the employee form without entering a name")
    public void iSaveTheEmployeeFormWithoutEnteringAName() {
        ctx.addEmployee().clickSave();
    }

    @When("I search the employee list by the new employee's id")
    public void iSearchTheEmployeeListByTheNewEmployeesId() {
        ctx.employees().searchByEmployeeId(ctx.newEmployeeId());
    }

    @When("I search the employee list by employee id {string}")
    public void iSearchTheEmployeeListByEmployeeId(String id) {
        ctx.employees().searchByEmployeeId(id);
    }

    @Then("the employee list reports at least {int} record")
    public void theEmployeeListReportsAtLeastRecord(int min) {
        assertTrue(ctx.employees().recordCount() >= min, ctx.employees().recordsText());
    }

    @Then("the employee list shows at least {int} row")
    public void theEmployeeListShowsAtLeastRow(int min) {
        assertTrue(ctx.employees().rowCount() >= min, "Rows: " + ctx.employees().rowCount());
    }

    @Then("the employee list reports exactly {int} record")
    public void theEmployeeListReportsExactlyRecord(int count) {
        assertEquals(ctx.employees().recordCount(), count, ctx.employees().recordsText());
    }

    @Then("the employee list reports no records")
    public void theEmployeeListReportsNoRecords() {
        assertEquals(ctx.employees().recordsText(), "No Records Found");
        assertEquals(ctx.employees().rowCount(), 0, "Rows");
    }

    @Then("the first employee row shows the new employee's id and name")
    public void theFirstEmployeeRowShowsTheNewEmployeesIdAndName() {
        List<String> row = ctx.employees().row(0);
        assertTrue(row.contains(ctx.newEmployeeId()), "Id in " + row);
        assertTrue(row.stream().anyMatch(c -> c.startsWith(ctx.newFirstName())), "First name in " + row);
        assertTrue(row.contains(ctx.newLastName()), "Last name in " + row);
    }

    @Then("I am on the {string} page of the new employee")
    public void iAmOnThePageOfTheNewEmployee(String title) {
        PersonalDetailsPage page = ctx.personalDetails();
        assertEquals(page.title(), title, "Page title");
        assertTrue(ctx.driver().getCurrentUrl().contains("/viewPersonalDetails/"), ctx.driver().getCurrentUrl());
    }

    @Then("the personal details show the new employee's first and last name")
    public void thePersonalDetailsShowTheNewEmployeesFirstAndLastName() {
        PersonalDetailsPage page = ctx.personalDetails();
        assertEquals(page.firstName(), ctx.newFirstName(), "First name");
        assertEquals(page.lastName(), ctx.newLastName(), "Last name");
        assertEquals(page.employeeName(), ctx.newFirstName() + " " + ctx.newLastName(), "Header name");
    }

    @Then("the employee form shows {int} {string} errors")
    public void theEmployeeFormShowsErrors(int count, String message) {
        List<String> errors = ctx.addEmployee().validationErrors();
        assertEquals(errors.stream().filter(message::equals).count(), count, "Errors: " + errors);
    }
}
