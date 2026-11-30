package com.cura.bdd.steps;

import com.cura.bdd.context.ScenarioContext;
import io.cucumber.java.en.Then;

import java.util.Map;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public class HistorySteps {

    private final ScenarioContext ctx;

    public HistorySteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    @Then("the history is empty")
    public void theHistoryIsEmpty() {
        assertTrue(ctx.history().isEmpty(), "History shows no appointment");
        assertEquals(ctx.history().count(), 0, "History panels");
    }

    @Then("the history has {int} appointments")
    public void theHistoryHasAppointments(int count) {
        assertEquals(ctx.history().count(), count, "History panels");
    }

    @Then("history entry {int} shows:")
    public void historyEntryShows(int index, Map<String, String> expected) {
        Map<String, String> entry = ctx.history().appointments().get(index - 1);
        expected.forEach((key, value) -> assertEquals(entry.get(key), value == null ? "" : value, key));
    }
}
