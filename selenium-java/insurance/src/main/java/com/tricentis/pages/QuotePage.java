package com.tricentis.pages;

import com.tricentis.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The automobile insurance quote form (app.php): one page with five steps shown one at a time.
 * Vehicle, insurant, product and quote fields are filled from plain-English keys used in the feature tables.
 */
public class QuotePage extends BasePage {

    /** Step name -> an input that is only visible while that step is shown. */
    private static final Map<String, By> STEP_MARKERS = new LinkedHashMap<>();

    static {
        STEP_MARKERS.put("Enter Vehicle Data", By.id("make"));
        STEP_MARKERS.put("Enter Insurant Data", By.id("firstname"));
        STEP_MARKERS.put("Enter Product Data", By.id("startdate"));
        STEP_MARKERS.put("Select Price Option", By.id("priceTable"));
        STEP_MARKERS.put("Send Quote", By.id("email"));
    }

    /** Feature-table key -> input id. */
    private static final Map<String, String> FIELD_IDS = Map.ofEntries(
            Map.entry("make", "make"),
            Map.entry("engine performance", "engineperformance"),
            Map.entry("date of manufacture", "dateofmanufacture"),
            Map.entry("number of seats", "numberofseats"),
            Map.entry("fuel type", "fuel"),
            Map.entry("list price", "listprice"),
            Map.entry("license plate number", "licenseplatenumber"),
            Map.entry("annual mileage", "annualmileage"),
            Map.entry("first name", "firstname"),
            Map.entry("last name", "lastname"),
            Map.entry("date of birth", "birthdate"),
            Map.entry("street address", "streetaddress"),
            Map.entry("country", "country"),
            Map.entry("zip code", "zipcode"),
            Map.entry("city", "city"),
            Map.entry("occupation", "occupation"),
            Map.entry("website", "website"),
            Map.entry("start date", "startdate"),
            Map.entry("insurance sum", "insurancesum"),
            Map.entry("merit rating", "meritrating"),
            Map.entry("damage insurance", "damageinsurance"),
            Map.entry("courtesy car", "courtesycar"),
            Map.entry("e-mail", "email"),
            Map.entry("phone", "phone"),
            Map.entry("username", "username"),
            Map.entry("password", "password"),
            Map.entry("confirm password", "confirmpassword"),
            Map.entry("comments", "Comments"));

    private static final Map<String, String> HOBBY_IDS = Map.of(
            "Speeding", "speeding", "Bungee Jumping", "bungeejumping",
            "Cliff Diving", "cliffdiving", "Skydiving", "skydiving", "Other", "other");

    private static final Map<String, String> OPTIONAL_PRODUCT_IDS = Map.of(
            "Euro Protection", "EuroProtection", "Legal Defense Insurance", "LegalDefenseInsurance");

    private static final By PRICE_TABLE = By.id("priceTable");
    private static final By SUCCESS_ALERT = By.cssSelector(".sweet-alert.visible");
    private static final By SUCCESS_TITLE = By.cssSelector(".sweet-alert.visible h2");

    public QuotePage(WebDriver driver) {
        super(driver);
    }

    /** Goes through the home page so the app records the vehicle type; opening app.php directly leaves it undefined. */
    public QuotePage open() {
        driver.get(ConfigReader.baseUrl() + "/index.php");
        click(By.id("nav_automobile"));
        waitForVisible(By.id("make"));
        return this;
    }

    public String currentStep() {
        return STEP_MARKERS.entrySet().stream()
                .filter(e -> isVisible(e.getValue()))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse("unknown");
    }

    public QuotePage waitForStep(String step) {
        waitForVisible(STEP_MARKERS.get(step));
        return this;
    }

    /**
     * Clicks the visible step's Next button (one per step, all with class "next"). Steps slide in with an
     * animation, so wait for a visible button first and for the step to change afterwards.
     */
    public QuotePage next() {
        String before = currentStep();
        WebElement visible = waitUntil(d -> d.findElements(By.cssSelector("button.next")).stream()
                .filter(WebElement::isDisplayed).findFirst().orElse(null));
        visible.click();
        waitUntil(d -> !currentStep().equals(before));
        return this;
    }

    public List<String> makeOptions() {
        return options(By.id("make"));
    }

    private List<String> options(By select) {
        return new Select(waitForVisible(select)).getOptions().stream().map(o -> o.getText().trim()).toList();
    }

    /** Fills only the keys present. Dropdowns are matched by visible text; dates are typed and the picker closed. */
    public QuotePage fill(Map<String, String> form) {
        form.forEach((key, value) -> {
            switch (key) {
                case "gender" -> clickLabel("Male".equalsIgnoreCase(value) ? "gendermale" : "genderfemale");
                case "hobbies" -> splitAndClick(value, HOBBY_IDS);
                case "optional products" -> splitAndClick(value, OPTIONAL_PRODUCT_IDS);
                default -> setField(key, value);
            }
        });
        return this;
    }

    private void setField(String key, String value) {
        String id = FIELD_IDS.get(key);
        if (id == null) {
            throw new IllegalArgumentException("Unknown form field: " + key);
        }
        WebElement element = waitForVisible(By.id(id));
        if ("select".equalsIgnoreCase(element.getTagName())) {
            new Select(element).selectByVisibleText(value);
        } else {
            element.clear();
            element.sendKeys(value);
            if (id.contains("date")) {
                element.sendKeys(Keys.ESCAPE); // close the jQuery UI date picker
            }
        }
    }

    private void splitAndClick(String commaSeparated, Map<String, String> ids) {
        for (String label : commaSeparated.split(",")) {
            String id = ids.get(label.trim());
            if (id == null) {
                throw new IllegalArgumentException("Unknown option: " + label);
            }
            clickLabel(id);
        }
    }

    /** Radios and checkboxes are custom-styled and wrapped in their label, so the label is the clickable element. */
    private void clickLabel(String inputId) {
        click(By.xpath("//label[input[@id='" + inputId + "']]"));
    }

    /** The price radios sit in the table footer and their labels are not clickable, so the input is clicked via JavaScript. */
    public QuotePage selectPriceOption(String option) {
        waitForVisible(PRICE_TABLE);
        WebElement radio = driver.findElement(By.id("select" + option.toLowerCase()));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", radio);
        waitUntil(d -> radio.isSelected());
        return this;
    }

    /** Price option names from the table header, e.g. Silver, Gold, Platinum, Ultimate. */
    public List<String> priceOptions() {
        waitForVisible(PRICE_TABLE);
        waitUntil(d -> !readPriceOptions().isEmpty());
        return readPriceOptions();
    }

    private List<String> readPriceOptions() {
        // textContent rather than getText: the table fades in, and WebDriver's visible-text rule returns "" meanwhile.
        return driver.findElements(By.cssSelector("#priceTable thead th")).stream()
                .map(e -> e.getDomProperty("textContent").trim()).filter(t -> !t.isEmpty()).toList();
    }

    /** Yearly prices in the first body row, e.g. ["122", "233", "344", "455"]. */
    public List<String> yearlyPrices() {
        List<WebElement> cells = waitForVisible(PRICE_TABLE).findElements(By.cssSelector("tbody tr:first-child td"));
        return cells.stream().skip(1).map(e -> e.getDomProperty("textContent").trim()).toList();
    }

    /** The validation message shown for a field, or "" when the field is valid. */
    public String fieldError(String key) {
        String id = FIELD_IDS.get(key);
        WebElement input = driver.findElement(By.id(id));
        Object text = ((JavascriptExecutor) driver).executeScript(
                "const f = arguments[0].closest('.field'); const e = f ? f.querySelector('.error') : null;"
                        + " return e ? e.textContent.trim() : '';", input);
        return String.valueOf(text);
    }

    public QuotePage waitForFieldError(String key, String expected) {
        waitUntil(d -> fieldError(key).equals(expected));
        return this;
    }

    public QuotePage sendEmail() {
        click(By.id("sendemail"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(SUCCESS_ALERT));
        return this;
    }

    public String successMessage() {
        return text(SUCCESS_TITLE);
    }

    private boolean isVisible(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }
}
