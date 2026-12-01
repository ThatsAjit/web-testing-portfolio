package com.xyzbank.bdd.hooks;

import com.xyzbank.bdd.context.ScenarioContext;
import com.xyzbank.driver.DriverFactory;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Every scenario gets a brand-new browser. The bank keeps all of its data in localStorage,
 * so a fresh browser profile means the seed customers and zero balances every time.
 * Failed scenarios get a screenshot embedded in the Cucumber HTML report.
 */
public class Hooks {

    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);
    private final ScenarioContext context;

    public Hooks(ScenarioContext context) {
        this.context = context;
    }

    @Before
    public void startBrowser(Scenario scenario) {
        LOG.info("Starting scenario: {}", scenario.getName());
        DriverFactory.initDriver();
        context.setDriver(DriverFactory.getDriver());
    }

    @After
    public void stopBrowser(Scenario scenario) {
        if (scenario.isFailed() && DriverFactory.hasDriver()) {
            byte[] png = ((TakesScreenshot) DriverFactory.getDriver()).getScreenshotAs(OutputType.BYTES);
            scenario.attach(png, "image/png", "Failure screenshot");
        }
        DriverFactory.quitDriver();
        LOG.info("Finished scenario: {} -> {}", scenario.getName(), scenario.getStatus());
    }
}
