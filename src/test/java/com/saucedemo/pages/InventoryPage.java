package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * InventoryPage.java  –  com.saucedemo.pages package
 *
 * PURPOSE:
 *   This class is the Page Object Model (POM) representation of the
 *   SauceDemo Inventory / Products Page (the page after a successful login).
 *
 * PAGE STRUCTURE (HTML elements we interact with):
 *   - Page header title      : <span class="title">Products</span>
 *   - Product sort dropdown  : <select class="product_sort_container">
 *   - Individual product names: <div class="inventory_item_name">
 *   - Individual prices      : <div class="inventory_item_price">
 *   - Add-to-cart buttons    : <button id="add-to-cart-{product-name}">
 *   - Remove buttons         : <button id="remove-{product-name}">
 *   - Cart badge (item count): <span class="shopping_cart_badge">
 *   - Cart icon link         : <a class="shopping_cart_link">
 *   - Hamburger menu button  : <button id="react-burger-menu-btn">
 *   - Sidebar logout link    : <a id="logout_sidebar_link">
 *   - Sidebar reset link     : <a id="reset_sidebar_link">
 */
public class InventoryPage {

    // The WebDriver instance injected via the constructor (same pattern as LoginPage).
    private WebDriver driver;

    // =========================================================================
    // ELEMENT LOCATORS
    // =========================================================================

    // The "Products" heading at the top of the inventory page.
    private By lblHeaderTitle = By.className("title");

    // ---- ADD-TO-CART BUTTONS (one per product) ----
    // Each product has a uniquely-IDed button following the pattern:
    // "add-to-cart-{kebab-case-product-name}"

    private By btnAddBackpack    = By.id("add-to-cart-sauce-labs-backpack");
    private By btnAddBikeLight   = By.id("add-to-cart-sauce-labs-bike-light");
    private By btnAddBoltTShirt  = By.id("add-to-cart-sauce-labs-bolt-t-shirt");
    private By btnAddFleeceJacket= By.id("add-to-cart-sauce-labs-fleece-jacket");

    // ---- REMOVE BUTTONS ----
    // After adding an item, the Add button is replaced by a Remove button.
    private By btnRemoveBackpack  = By.id("remove-sauce-labs-backpack");
    private By btnRemoveBikeLight = By.id("remove-sauce-labs-bike-light");

    // The cart badge showing how many items are currently in the shopping cart.
    // It only appears in the DOM once at least one item has been added.
    private By lblCartBadge = By.className("shopping_cart_badge");

    // The cart icon (shopping bag) – clicking this navigates to the Cart page.
    private By lnkShoppingCart = By.className("shopping_cart_link");

    // The product sort dropdown (A-Z, Z-A, Price low-high, Price high-low).
    private By drpProductSort = By.className("product_sort_container");

    // All product name labels on the page (used for verifying sort order).
    private By lblAllProductNames = By.className("inventory_item_name");

    // All product price labels on the page (used for verifying price sort).
    private By lblAllProductPrices = By.className("inventory_item_price");

    // The hamburger (≡) menu button in the top-left corner.
    private By btnHamburgerMenu = By.id("react-burger-menu-btn");

    // The "Logout" link inside the expanded sidebar menu.
    private By lnkLogout = By.id("logout_sidebar_link");

    // The "Reset App State" link inside the expanded sidebar menu.
    private By lnkResetAppState = By.id("reset_sidebar_link");

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * InventoryPage(WebDriver driver)
     *
     * Receives the active WebDriver from the calling test class.
     * At this point the browser is already on the inventory page because
     * the test class logged in before constructing this object.
     *
     * @param driver  The live WebDriver session.
     */
    public InventoryPage(WebDriver driver) {
        this.driver = driver;
    }

    // =========================================================================
    // GETTER / VERIFICATION METHODS
    // =========================================================================

    /**
     * getHeaderTitleText()
     *
     * Reads the text from the "Products" heading at the top of the page.
     * Used in tests to confirm that a successful login landed the user
     * on the correct page.
     *
     * Expected return value: "Products"
     *
     * @return The heading text as a String.
     */
    public String getHeaderTitleText() {
        return driver.findElement(lblHeaderTitle).getText();
    }

    /**
     * getCartBadgeCount()
     *
     * Reads the number shown on the shopping cart badge icon.
     * This number reflects how many distinct products are currently in the cart.
     *
     * Note: This method is only safe to call AFTER at least one item has been
     * added to the cart.  If no items are in the cart the badge element does
     * not exist in the DOM and findElement() would throw NoSuchElementException.
     *
     * @return The cart item count as a String (e.g., "1", "2", "3").
     */
    public String getCartBadgeCount() {
        return driver.findElement(lblCartBadge).getText();
    }

    /**
     * isCartBadgeAbsent()
     *
     * Returns true if the cart badge element is NOT present in the DOM,
     * which means the cart is empty.  Used after a "Reset App State" test.
     *
     * findElements() (plural) returns an empty List if nothing is found,
     * whereas findElement() (singular) would throw an exception.
     *
     * @return true if the badge is absent (cart empty), false if badge is present.
     */
    public boolean isCartBadgeAbsent() {
        // findElements returns a List; if its size is 0, the element does not exist.
        List<WebElement> badgeElements = driver.findElements(lblCartBadge);
        return badgeElements.isEmpty();
    }

    /**
     * getFirstProductName()
     *
     * Returns the name of the FIRST product in the current display order.
     * After applying a sort, this tells us which product appears at the top,
     * letting us assert that the sort worked correctly.
     *
     * @return The name text of the first visible product (e.g., "Sauce Labs Backpack").
     */
    public String getFirstProductName() {
        // findElements returns ALL matching elements; get(0) is the first one.
        List<WebElement> allNames = driver.findElements(lblAllProductNames);
        return allNames.get(0).getText();
    }

    /**
     * getFirstProductPrice()
     *
     * Returns the price label of the FIRST product in the current display order.
     * Used after applying "Price (Low to High)" sort to assert the cheapest
     * item appears first.
     *
     * @return The price text of the first visible product (e.g., "$7.99").
     */
    public String getFirstProductPrice() {
        List<WebElement> allPrices = driver.findElements(lblAllProductPrices);
        return allPrices.get(0).getText();
    }

    // =========================================================================
    // ADD-TO-CART ACTION METHODS
    // =========================================================================

    /**
     * addBackpackToCart()
     *
     * Clicks the "Add to cart" button for the "Sauce Labs Backpack" product.
     * After clicking, the button text changes to "Remove" and the cart badge
     * count increments by 1.
     */
    public void addBackpackToCart() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnAddBackpack);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    public void addBikeLightToCart() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnAddBikeLight);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    public void addBoltTShirtToCart() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnAddBoltTShirt);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    public void addFleeceJacketToCart() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnAddFleeceJacket);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    // =========================================================================
    // REMOVE-FROM-CART ACTION METHODS
    // =========================================================================

    public void removeBackpackFromCart() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnRemoveBackpack);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    public void removeBikeLightFromCart() {
        org.openqa.selenium.WebElement btn = driver.findElement(btnRemoveBikeLight);
        ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
    }

    // =========================================================================
    // SORT / NAVIGATION ACTION METHODS
    // =========================================================================

    /**
     * sortProducts(String sortValue)
     *
     * Uses the Selenium Select class to interact with the dropdown and choose
     * a sort option.  The Select class is specifically designed for HTML
     * <select> dropdowns – it is NOT needed for custom JS dropdowns.
     *
     * Valid sortValue options (matched to the HTML option 'value' attributes):
     *   "az"   → Name (A to Z)
     *   "za"   → Name (Z to A)
     *   "lohi" → Price (Low to High)
     *   "hilo" → Price (High to Low)
     *
     * @param sortValue  The HTML value attribute of the desired <option>.
     */
    public void sortProducts(String sortValue) {
        // Step 1: Locate the <select> element.
        WebElement sortDropdownElement = driver.findElement(drpProductSort);

        // Step 2: Wrap it in a Select object to gain access to selectByValue().
        Select sortDropdown = new Select(sortDropdownElement);

        // Step 3: Select the option whose 'value' attribute matches sortValue.
        sortDropdown.selectByValue(sortValue);
    }

    /**
     * clickCartIcon()
     *
     * Clicks the shopping cart icon in the top-right corner of the page,
     * navigating the browser to the Cart review page.
     */
    public void clickCartIcon() {
        driver.findElement(lnkShoppingCart).click();
    }

    /**
     * openHamburgerMenu()
     *
     * Clicks the hamburger (≡) menu button to slide open the sidebar.
     * The sidebar contains links for Logout, About, and Reset App State.
     * A brief wait may be needed after this call for the animation to complete.
     */
    public void openHamburgerMenu() {
        driver.findElement(btnHamburgerMenu).click();
    }

    /**
     * clickLogout()
     *
     * Clicks the Logout sidebar link using a two-step approach:
     *
     * STEP 1  –  WebDriverWait(10 s): Confirms the logout link is present and
     *            enabled in the DOM (the sidebar animation has rendered it).
     *
     * STEP 2  –  JavascriptExecutor click: Fires the click event directly on
     *            the element's DOM node, bypassing any CSS z-order overlay.
     *
     * WHY JavascriptExecutor instead of a normal Selenium click?
     * SauceDemo's sidebar uses a React Motion animation that renders a
     * transparent overlay <div> across the entire sidebar panel while it is
     * sliding in.  Selenium's normal WebElement.click() fires at the element's
     * centre co-ordinates; if the overlay is on top at that moment, the click
     * is intercepted by the overlay (not the <a> tag) and no navigation occurs.
     * JavascriptExecutor bypasses the rendered layer entirely — it dispatches
     * a synthetic MouseEvent directly to the DOM node regardless of what is
     * visually on top of it, so the click is always received by the logout link.
     */
    public void clickLogout() {
        // Step 1: Wait for the element to exist and be enabled (not disabled in HTML).
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement logoutLink = wait.until(
                ExpectedConditions.elementToBeClickable(lnkLogout)
        );

        // Step 2: Click via JavaScript to bypass any animation overlay.
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", logoutLink);
    }

    /**
     * clickResetAppState()
     *
     * Waits for the Reset App State sidebar link to be present, then fires
     * a JavaScript click to bypass the sidebar animation overlay.
     * See clickLogout() Javadoc for the full explanation of why JS click is used.
     */
    public void clickResetAppState() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement resetLink = wait.until(
                ExpectedConditions.elementToBeClickable(lnkResetAppState)
        );
        // JavaScript click bypasses any overlay element that might intercept the click.
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", resetLink);
    }
}
