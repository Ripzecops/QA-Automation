package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

/**
 * OverviewPage.java  –  com.saucedemo.pages package
 *
 * PURPOSE:
 *   POM representation of the SauceDemo Checkout Step Two (Overview) page.
 *   URL pattern: https://www.saucedemo.com/checkout-step-two.html
 *
 *   This page shows a summary of the order: the items, individual prices,
 *   item total, tax, and grand total.  The user finalises the purchase by
 *   clicking the "Finish" button.
 *
 * PAGE STRUCTURE (HTML elements we interact with):
 *   - "Finish" button       : <button id="finish">
 *   - "Cancel" button       : <button id="cancel">
 *   - Item total label      : <div class="summary_subtotal_label">
 *   - Tax label             : <div class="summary_tax_label">
 *   - Grand total label     : <div class="summary_total_label">
 */
public class OverviewPage {

    // WebDriver injected via the constructor.
    private WebDriver driver;

    // =========================================================================
    // ELEMENT LOCATORS
    // =========================================================================

    // The "Finish" button – clicking this places the order and navigates to
    // the Success / Confirmation page.
    private By btnFinish = By.id("finish");

    // The "Cancel" button – cancels the checkout and goes back to Inventory.
    private By btnCancel = By.id("cancel");

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * OverviewPage(WebDriver driver)
     *
     * @param driver  The active WebDriver session (browser is on checkout-step-two).
     */
    public OverviewPage(WebDriver driver) {
        this.driver = driver;
    }

    // =========================================================================
    // ACTION METHODS
    // =========================================================================

    /**
     * clickFinish()
     *
     * Navigates to the Order Overview page finish action using a TWO-STAGE
     * explicit wait strategy.
     *
     * STAGE 1 – URL confirmation (up to 20 s):
     *   After CheckoutPage clicks "Continue", the browser navigates from
     *   checkout-step-one.html to checkout-step-two.html.  On the FIRST
     *   checkout run in a fresh Chrome session, this navigation can take
     *   several seconds (cold-start: DNS, page assets, React hydration).
     *   We wait for the URL to contain "checkout-step-two" to confirm that
     *   the navigation has ACTUALLY COMPLETED before we search for any element.
     *
     * STAGE 2 – Element visibility (up to 10 s):
     *   Once we know the correct page has loaded, we wait for the #finish
     *   button to be visible in the DOM before clicking it.
     *   visibilityOfElementLocated() is used (rather than elementToBeClickable)
     *   because SauceDemo's finish button is always enabled when visible.
     *
     * WHY NOT just elementToBeClickable with a long timeout?
     *   If the Continue button click silently failed and the browser never
     *   navigated (e.g., a form validation error we didn't detect), a single
     *   long wait would spin for 20+ seconds on the wrong page.  Splitting
     *   into URL-check + element-check catches this scenario early with a
     *   clear "wrong URL" timeout message.
     */
    public void clickFinish() {
        // ---- Stage 1: Wait for URL to confirm navigation to overview page ----
        WebDriverWait urlWait = new WebDriverWait(driver, Duration.ofSeconds(20));
        urlWait.until(ExpectedConditions.urlContains("checkout-step-two"));

        // ---- Stage 2: Wait for #finish button to be visible, then click ----
        WebDriverWait btnWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement finishButton = btnWait.until(
                ExpectedConditions.visibilityOfElementLocated(btnFinish)
        );
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", finishButton);
    }

    /**
     * clickCancel()
     *
     * Clicks "Cancel" to abort the checkout and return to the Inventory page.
     */
    public void clickCancel() {
        driver.findElement(btnCancel).click();
    }
}
