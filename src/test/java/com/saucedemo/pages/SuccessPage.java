package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * SuccessPage.java  –  com.saucedemo.pages package
 *
 * PURPOSE:
 *   POM representation of the SauceDemo Order Confirmation page.
 *   URL pattern: https://www.saucedemo.com/checkout-complete.html
 *
 *   This page is displayed after a successful order is placed by clicking
 *   "Finish" on the Overview page.  It shows a green tick animation and the
 *   message "Thank you for your order!".
 *
 * PAGE STRUCTURE (HTML elements we interact with):
 *   - Success heading : <h2 class="complete-header">Thank you for your order!</h2>
 *   - Success subtext : <div class="complete-text">
 *   - Back home button: <button id="back-to-products">
 */
public class SuccessPage {

    // WebDriver injected via the constructor.
    private WebDriver driver;

    // =========================================================================
    // ELEMENT LOCATORS
    // =========================================================================

    // The "Thank you for your order!" heading text element.
    private By lblSuccessHeader = By.className("complete-header");

    // The secondary confirmation text below the heading.
    private By lblSuccessSubText = By.className("complete-text");

    // The "Back Home" button that returns the user to the Inventory page.
    private By btnBackHome = By.id("back-to-products");

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * SuccessPage(WebDriver driver)
     *
     * @param driver  The active WebDriver session (browser is on checkout-complete).
     */
    public SuccessPage(WebDriver driver) {
        this.driver = driver;
    }

    // =========================================================================
    // GETTER / VERIFICATION METHODS
    // =========================================================================

    /**
     * getSuccessHeaderText()
     *
     * Waits for the checkout-complete page URL to load, then reads and returns
     * the confirmation heading text.
     *
     * @return The success heading text (e.g., "Thank you for your order!").
     */
    public String getSuccessHeaderText() {
        // Wait for the success page URL to confirm we arrived on checkout-complete.
        WebDriverWait urlWait = new WebDriverWait(driver, Duration.ofSeconds(15));
        urlWait.until(ExpectedConditions.urlContains("checkout-complete"));

        // Now safely read the heading text.
        return driver.findElement(lblSuccessHeader).getText();
    }

    /**
     * isSuccessHeaderDisplayed()
     *
     * Returns true if the success heading element is visible on the page.
     * Used as an alternative assertion style (assertTrue) in some E2E tests.
     *
     * @return true if the element is displayed, false otherwise.
     */
    public boolean isSuccessHeaderDisplayed() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblSuccessHeader)).isDisplayed();
    }

    // =========================================================================
    // ACTION METHODS
    // =========================================================================

    /**
     * clickBackHome()
     *
     * Clicks the "Back Home" button, navigating the user back to the
     * Inventory page to continue shopping.
     */
    public void clickBackHome() {
        driver.findElement(btnBackHome).click();
    }
}
