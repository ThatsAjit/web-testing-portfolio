package com.ecommerce.pages;

import com.ecommerce.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/** Store front: product catalog, category filter and pagination. */
public class HomePage extends BasePage {

    private static final By PRODUCT_CARDS = By.cssSelector("#tbodyid .card");
    private static final By PRODUCT_TITLES = By.cssSelector("#tbodyid .card-title a");
    private static final By PRODUCT_PRICES = By.cssSelector("#tbodyid .card-block h5");
    private static final By NEXT_PAGE = By.id("next2");
    private static final By PREVIOUS_PAGE = By.id("prev2");
    private static final By CART_LINK = By.id("cartur");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(ConfigReader.baseUrl() + "/index.html");
        return waitForProducts();
    }

    public HomePage waitForProducts() {
        waitForAll(PRODUCT_CARDS);
        return this;
    }

    public List<String> productNames() {
        return texts(PRODUCT_TITLES);
    }

    public List<String> productPrices() {
        return texts(PRODUCT_PRICES);
    }

    /** The catalog re-renders asynchronously, so elements can go stale mid-read; retry a few times. */
    private List<String> texts(By locator) {
        StaleElementReferenceException last = null;
        for (int attempt = 0; attempt < 5; attempt++) {
            try {
                return driver.findElements(locator).stream().map(e -> e.getText().trim()).toList();
            } catch (StaleElementReferenceException e) {
                last = e;
            }
        }
        throw last;
    }

    public int productCount() {
        return productNames().size();
    }

    /** Category link text as shown in the sidebar: Phones, Laptops or Monitors. */
    public HomePage selectCategory(String category) {
        List<String> before = productNames();
        click(By.xpath("//a[@id='itemc' and normalize-space()='" + category + "']"));
        waitUntil(d -> !productNames().isEmpty() && !productNames().equals(before));
        return this;
    }

    public HomePage goToNextPage() {
        return page(NEXT_PAGE);
    }

    public HomePage goToPreviousPage() {
        return page(PREVIOUS_PAGE);
    }

    private HomePage page(By button) {
        List<String> before = productNames();
        WebElement btn = waitForClickable(button);
        scrollIntoView(btn);
        btn.click();
        waitUntil(d -> !productNames().isEmpty() && !productNames().equals(before));
        return this;
    }

    public ProductPage openProduct(String name) {
        click(By.xpath("//a[@class='hrefch' and normalize-space()='" + name + "']"));
        return new ProductPage(driver).waitForLoad();
    }

    public ProductPage openFirstProduct() {
        return openProduct(productNames().get(0));
    }

    public CartPage openCart() {
        click(CART_LINK);
        return new CartPage(driver);
    }
}
