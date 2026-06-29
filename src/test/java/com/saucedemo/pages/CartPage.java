package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * CartPage.java  –  com.saucedemo.pages package
 *
 * PURPOSE:
 *   POM representation of the SauceDemo Cart Review page.
 *   URL pattern: https://www.saucedemo.com/cart.html
 *
 *   This page displays the list of products currently in the shopping cart
 *   along with their names, quantities and prices.  From here the user can
 *   either continue shopping or proceed to checkout.
 *
 * PAGE STRUCTURE (HTML elements we interact with):
 *   - Cart item rows        : <div class="cart_item">
 *   - Cart item name labels : <div class="inventory_item_name">
 *   - "Continue Shopping"   : <button id="continue-shopping">
 *   - "Checkout" button     : <button id="checkout">
 */
public class CartPage {

    // WebDriver injected via the constructor – same pattern as all POM classes.
    private WebDriver driver;

    // =========================================================================
    // ELEMENT LOCATORS
    // =========================================================================

    // The "Checkout" button that advances the user to the checkout form.
    private By btnCheckout = By.id("checkout");

    // The "Continue Shopping" button that takes the user back to the inventory.
    private By btnContinueShopping = By.id("continue-shopping");

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * CartPage(WebDriver driver)
     *
     * @param driver  The active WebDriver session (browser is already on the cart page).
     */
    public CartPage(WebDriver driver) {
        this.driver = driver;
    }

    // =========================================================================
    // ACTION METHODS
    // =========================================================================

    /**
     * clickContinueShopping()
     *
     * Navigates the user back to the Inventory page without placing an order.
     * Used to add more items before returning to checkout.
     */
    public void clickContinueShopping() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnContinueShopping);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    /**
     * clickCheckout()
     *
     * Clicks the "Checkout" button to proceed to the checkout form.
     */
    public void clickCheckout() {
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        org.openqa.selenium.WebElement btn = driver.findElement(btnCheckout);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }
}
