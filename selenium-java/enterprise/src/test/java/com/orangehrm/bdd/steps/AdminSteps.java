package com.orangehrm.bdd.steps;

import com.orangehrm.bdd.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import java.util.List;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class AdminSteps {

    private final ScenarioContext ctx;

    public AdminSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @When("I search the user list by username {string}")
    public void iSearchTheUserListByUsername(String username) {
        ctx.users().searchByUsername(username);
    }

    @Then("the user list reports at least {int} record")
    public void theUserListReportsAtLeastRecord(int min) {
        assertTrue(ctx.users().recordCount() >= min, ctx.users().recordsText());
    }

    @Then("the user list reports exactly {int} record")
    public void theUserListReportsExactlyRecord(int count) {
        assertEquals(ctx.users().recordCount(), count, ctx.users().recordsText());
    }

    @Then("the user list reports no records")
    public void theUserListReportsNoRecords() {
        assertEquals(ctx.users().recordsText(), "No Records Found");
    }

    @Then("the admin tabs include:")
    public void theAdminTabsInclude(List<String> expected) {
        List<String> tabs = ctx.users().topTabs();
        for (String tab : expected) {
            assertTrue(tabs.contains(tab), tab + " in " + tabs);
        }
    }

    @Then("the first user row shows username {string} with role {string} and status {string}")
    public void theFirstUserRowShows(String username, String role, String status) {
        List<String> row = ctx.users().row(0);
        assertTrue(row.contains(username), "Username in " + row);
        assertTrue(row.contains(role), "Role in " + row);
        assertTrue(row.contains(status), "Status in " + row);
    }
}
