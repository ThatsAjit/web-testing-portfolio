package com.ecommerce.bdd.context;

import com.ecommerce.pages.CartPage;
import com.ecommerce.pages.HomePage;
import com.ecommerce.pages.ProductPage;
import org.openqa.selenium.WebDriver;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private HomePage home;
    private ProductPage product;
    private CartPage cart;

    /** Product name to numeric price for everything added to the cart in this scenario, in order. */
    private final Map<String, String> addedProducts = new LinkedHashMap<>();

    private List<String> catalogSnapshot = List.of();
    private String catalogCardName;
    private String catalogCardPrice;
    private String lastAlert;
    private String cartTotal;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public HomePage home() {
        return home;
    }

    public void setHome(HomePage home) {
        this.home = home;
    }

    public ProductPage product() {
        return product;
    }

    public void setProduct(ProductPage product) {
        this.product = product;
    }

    public CartPage cart() {
        return cart;
    }

    public void setCart(CartPage cart) {
        this.cart = cart;
    }

    public Map<String, String> addedProducts() {
        return addedProducts;
    }

    public int expectedCartTotal() {
        return addedProducts.values().stream().mapToInt(Integer::parseInt).sum();
    }

    public List<String> catalogSnapshot() {
        return catalogSnapshot;
    }

    public void setCatalogSnapshot(List<String> catalogSnapshot) {
        this.catalogSnapshot = catalogSnapshot;
    }

    public String catalogCardName() {
        return catalogCardName;
    }

    public String catalogCardPrice() {
        return catalogCardPrice;
    }

    public void rememberCatalogCard(String name, String price) {
        this.catalogCardName = name;
        this.catalogCardPrice = price;
    }

    public String lastAlert() {
        return lastAlert;
    }

    public void setLastAlert(String lastAlert) {
        this.lastAlert = lastAlert;
    }

    public String cartTotal() {
        return cartTotal;
    }

    public void setCartTotal(String cartTotal) {
        this.cartTotal = cartTotal;
    }
}
