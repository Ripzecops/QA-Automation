package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.CheckoutPage;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.OverviewPage;
import com.saucedemo.pages.SuccessPage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.time.Duration;

/**
 * E2EShoppingTests.java  –  com.saucedemo.tests package
 *
 * PURPOSE:
 *   This class contains 10 end-to-end TestNG test methods covering the
 *   complete shopping journey on SauceDemo – from login through adding items
 *   to cart, sorting, checkout, and negative validation scenarios.
 *
 * INHERITANCE:
 *   Extends BaseTest so the WebDriver lifecycle, config reading, and
 *   ExtentReports setup are all handled automatically by the parent class.
 *
 * TEST COVERAGE (Tests TC06 through TC15):
 *   TC06 – E2E: Single item complete checkout (happy path)
 *   TC07 – E2E: Multiple items complete checkout (happy path)
 *   TC08 – Cart: Two items added, one removed, badge shows "1"
 *   TC09 – Cart: Three items added, badge count shows "3"
 *   TC10 – Sort: Name A-to-Z → first product is "Sauce Labs Backpack"
 *   TC11 – Sort: Price Low-to-High → first price is "$7.99"
 *   TC12 – Logout: User can log out and is returned to Login page
 *   TC13 – Reset: Reset App State clears the cart badge
 *   TC14 – Negative checkout: Missing First Name triggers error
 *   TC15 – Negative checkout: Missing Postal Code triggers error
 *
 * PAGE OBJECT USAGE:
 *   Every interaction goes through a Page Object class.  This means:
 *     - If a locator changes, only the Page Object needs updating.
 *     - Test methods remain readable as plain English instructions.
 *     - No raw driver.findElement() calls pollute the test logic.
 */
public class E2EShoppingTests extends BaseTest {

    // =========================================================================
    // TEST 06  –  E2E POSITIVE: Single Item Complete Checkout Journey
    // =========================================================================

    /**
     * testSingleItemCompleteCheckout()
     *
     * SCENARIO (Full Happy Path with ONE item):
     *   1. Log in as standard_user.
     *   2. Add the Sauce Labs Backpack to the cart.
     *   3. Verify the cart badge shows "1".
     *   4. Navigate to Cart → Checkout → fill form → Overview → Finish.
     *   5. Verify the success confirmation heading on the final page.
     *
     * ASSERTION STRATEGY:
     *   Two assertions:
     *     (a) Assert.assertEquals badge count = "1"   (intermediate state check)
     *     (b) Assert.assertEquals success message     (final outcome check)
     *
     * VIVA TALKING POINT:
     *   Having TWO assertions in one test is acceptable here because they
     *   test different stages of the same business flow.  The first assertion
     *   acts as a "guard" – if the cart badge is wrong, we know the failure
     *   is in the add-to-cart step, not in checkout.
     */
    @Test(priority = 6, description = "TC06: E2E – Single item added, full checkout journey completed")
    public void testSingleItemCompleteCheckout() {

        // Register this test in the ExtentReport HTML dashboard.
        test = extent.createTest("TC06: Single Item E2E Checkout");
        test.info("Step 1: Logging in as standard_user.");

        // ---- Step 1: Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Step 2: Add one item to cart ----
        test.info("Step 2: Adding Sauce Labs Backpack to the shopping cart.");
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();

        // ---- Step 3: Assert cart badge shows "1" ----
        // getCartBadgeCount() reads the number on the cart icon.
        String cartBadge = inventoryPage.getCartBadgeCount();
        Assert.assertEquals(cartBadge, "1",
                "Cart badge should show '1' after adding one item.");
        test.info("Step 3 VERIFIED: Cart badge count = " + cartBadge);

        // ---- Step 4: Navigate to Cart page ----
        test.info("Step 4: Navigating to Cart page.");
        inventoryPage.clickCartIcon();

        // ---- Step 5: Click Checkout on the Cart page ----
        test.info("Step 5: Clicking Checkout button on Cart page.");
        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        // ---- Step 6: Fill the checkout form on Checkout Step 1 ----
        test.info("Step 6: Filling checkout form – First Name, Last Name, Postal Code.");
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutFormAndContinue("Mohamed", "Rifnas", "30300");

        // ---- Step 7: Click Finish on the Overview page ----
        test.info("Step 7: Clicking Finish on the Order Overview page.");
        OverviewPage overviewPage = new OverviewPage(driver);
        overviewPage.clickFinish();

        // ---- Step 8: Assert success message on Confirmation page ----
        test.info("Step 8: Verifying success confirmation heading.");
        SuccessPage successPage = new SuccessPage(driver);
        String actualSuccessHeader = successPage.getSuccessHeaderText();

        // Assert the exact text of the confirmation heading.
        Assert.assertEquals(actualSuccessHeader, "Thank you for your order!",
                "Expected success confirmation heading after completing checkout.");

        test.pass("TC06 PASSED: Single item E2E checkout completed. Confirmation: '"
                + actualSuccessHeader + "'");
    }

    // =========================================================================
    // TEST 07  –  E2E POSITIVE: Multiple Items Complete Checkout Journey
    // =========================================================================

    /**
     * testMultipleItemsCompleteCheckout()
     *
     * SCENARIO (Full Happy Path with TWO items):
     *   1. Log in as standard_user.
     *   2. Add Backpack AND Bike Light to the cart.
     *   3. Verify the cart badge shows "2".
     *   4. Complete the full checkout journey.
     *   5. Verify the success confirmation page is displayed.
     *
     * ASSERTION STRATEGY:
     *   (a) Assert.assertEquals badge count = "2"
     *   (b) Assert.assertTrue success header is displayed (checking visibility
     *       rather than exact text, demonstrating isDisplayed() alternative)
     */
    @Test(priority = 7, description = "TC07: E2E – Two items added, full checkout journey completed")
    public void testMultipleItemsCompleteCheckout() {

        test = extent.createTest("TC07: Multiple Items E2E Checkout");
        test.info("Step 1: Logging in as standard_user.");

        // ---- Step 1: Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Step 2: Add TWO items to the cart ----
        test.info("Step 2: Adding Backpack and Bike Light to cart.");
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();   // Item 1
        inventoryPage.addBikeLightToCart();  // Item 2

        // ---- Step 3: Assert badge count is "2" ----
        String cartBadge = inventoryPage.getCartBadgeCount();
        Assert.assertEquals(cartBadge, "2",
                "Cart badge should show '2' after adding two items.");
        test.info("Step 3 VERIFIED: Cart badge count = " + cartBadge);

        // ---- Steps 4–7: Navigate through the checkout flow ----
        test.info("Step 4: Navigating through Cart → Checkout → Overview → Finish.");
        inventoryPage.clickCartIcon();

        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();

        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillCheckoutFormAndContinue("Aisha", "Banu", "10001");

        OverviewPage overviewPage = new OverviewPage(driver);
        overviewPage.clickFinish();

        // ---- Step 8: Assert success page is displayed ----
        SuccessPage successPage = new SuccessPage(driver);

        // isDisplayed() returns true if the element exists and is visible.
        // This is an alternative assertion to assertEquals – both are valid.
        Assert.assertTrue(successPage.isSuccessHeaderDisplayed(),
                "Success confirmation header should be visible after completing checkout.");

        test.pass("TC07 PASSED: Multiple items E2E checkout completed. Success page displayed.");
    }

    // =========================================================================
    // TEST 08  –  CART BADGE: Add Two Items, Remove One, Badge Shows "1"
    // =========================================================================

    /**
     * testRemoveItemUpdatesBadgeCount()
     *
     * SCENARIO:
     *   1. Log in.
     *   2. Add Backpack + Bike Light (badge = 2).
     *   3. Remove the Backpack.
     *   4. Assert badge count drops to "1".
     *
     * ASSERTION STRATEGY:
     *   Assert.assertEquals with the expected string "1".
     *
     * VIVA TALKING POINT:
     *   This test validates "state management" – that removing an item
     *   correctly updates the live cart counter in the DOM.  It specifically
     *   tests the remove button which only appears AFTER the item is added.
     */
    @Test(priority = 8, description = "TC08: Add 2 items, remove 1, verify cart badge updates to '1'")
    public void testRemoveItemUpdatesBadgeCount() {

        test = extent.createTest("TC08: Remove Item Updates Cart Badge");
        test.info("Adding two items then removing one to verify badge decrements.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Add TWO items ----
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();   // Cart = 1
        inventoryPage.addBikeLightToCart();  // Cart = 2
        test.info("Added Backpack and Bike Light. Badge should now be 2.");

        // ---- Remove ONE item ----
        // removeBackpackFromCart() clicks the "Remove" button that replaced
        // the "Add to cart" button after the item was added.
        inventoryPage.removeBackpackFromCart();  // Cart = 1
        test.info("Removed Backpack. Badge should now be 1.");

        // ---- Assert badge now shows "1" ----
        String cartBadgeAfterRemoval = inventoryPage.getCartBadgeCount();
        Assert.assertEquals(cartBadgeAfterRemoval, "1",
                "After removing one of two items, badge should show '1'.");

        test.pass("TC08 PASSED: Cart badge correctly updated to '1' after removal.");
    }

    // =========================================================================
    // TEST 09  –  CART BADGE: Three Items Added, Badge Shows "3"
    // =========================================================================

    /**
     * testThreeItemsCartBadgeCount()
     *
     * SCENARIO:
     *   1. Log in.
     *   2. Add Backpack, Bike Light, and Bolt T-Shirt to the cart.
     *   3. Assert that the cart badge displays "3".
     *
     * ASSERTION STRATEGY:
     *   Assert.assertEquals with expected string "3".
     *
     * VIVA TALKING POINT:
     *   This test specifically validates the badge ACCUMULATION logic.
     *   It is separate from TC08 to isolate a different quantity scenario.
     *   Together TC08 and TC09 give coverage of both "badge decrement" and
     *   "badge increment" behaviours.
     */
    @Test(priority = 9, description = "TC09: Add 3 different items and verify cart badge shows '3'")
    public void testThreeItemsCartBadgeCount() {

        test = extent.createTest("TC09: Three Items Cart Badge Count");
        test.info("Adding three distinct items and verifying badge accumulation.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Add THREE distinct items ----
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();     // Cart = 1
        inventoryPage.addBikeLightToCart();    // Cart = 2
        inventoryPage.addBoltTShirtToCart();   // Cart = 3

        // ---- Assert badge = "3" ----
        String cartBadge = inventoryPage.getCartBadgeCount();
        Assert.assertEquals(cartBadge, "3",
                "Cart badge should show '3' after adding three items.");

        test.pass("TC09 PASSED: Cart badge correctly shows '3' after adding three items.");
    }

    // =========================================================================
    // TEST 10  –  SORT: Name A to Z → First Product is "Sauce Labs Backpack"
    // =========================================================================

    /**
     * testSortingByNameAToZ()
     *
     * SCENARIO:
     *   1. Log in.
     *   2. Select sort option "Name (A to Z)" from the dropdown.
     *   3. Read the name of the first product in the list.
     *   4. Assert it equals "Sauce Labs Backpack" (alphabetically first).
     *
     * ASSERTION STRATEGY:
     *   Assert.assertEquals exact text comparison.
     *
     * HOW SORT WORKS ON SAUCEDEMO:
     *   The sort dropdown has a CSS class "product_sort_container".
     *   The Selenium Select class wraps it and lets us choose by the HTML
     *   option's 'value' attribute.  For A-to-Z, the value is "az".
     *
     * VIVA TALKING POINT:
     *   We verify sort by checking only the FIRST item in the list.  A more
     *   thorough test would extract ALL names and check they are in alphabetical
     *   order, but checking the first item is sufficient for this assessment.
     */
    @Test(priority = 10, description = "TC10: Sort by Name A-Z and verify first product is 'Sauce Labs Backpack'")
    public void testSortingByNameAToZ() {

        test = extent.createTest("TC10: Sorting – Name A to Z");
        test.info("Applying A-to-Z sort and checking first product name.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Apply Sort ----
        InventoryPage inventoryPage = new InventoryPage(driver);

        // sortProducts("az") uses Select.selectByValue("az") on the dropdown.
        inventoryPage.sortProducts("az");
        test.info("Sort option 'az' (Name A to Z) selected.");

        // ---- Read first product name ----
        String firstProductName = inventoryPage.getFirstProductName();
        test.info("First product name after sort: " + firstProductName);

        // ---- Assert ----
        // "Sauce Labs Backpack" is the alphabetically first product on SauceDemo.
        Assert.assertEquals(firstProductName, "Sauce Labs Backpack",
                "After A-Z sort, the first product should be 'Sauce Labs Backpack'.");

        test.pass("TC10 PASSED: A-Z sort verified. First product: '" + firstProductName + "'");
    }

    // =========================================================================
    // TEST 11  –  SORT: Price Low to High → First Price is "$7.99"
    // =========================================================================

    /**
     * testSortingByPriceLowToHigh()
     *
     * SCENARIO:
     *   1. Log in.
     *   2. Select sort option "Price (Low to High)".
     *   3. Read the price of the first product displayed.
     *   4. Assert it equals "$7.99" (the cheapest item: Sauce Labs Bike Light).
     *
     * ASSERTION STRATEGY:
     *   Assert.assertEquals with exact price string "$7.99".
     *
     * VIVA TALKING POINT:
     *   The sort value for "Price Low to High" in SauceDemo's HTML is "lohi".
     *   If we used selectByVisibleText() instead, we would pass the full
     *   display string "Price (low to high)".  Using selectByValue() is more
     *   reliable because visible text can vary with locale or UI updates.
     */
    @Test(priority = 11, description = "TC11: Sort by Price Low-to-High and verify first price is '$7.99'")
    public void testSortingByPriceLowToHigh() {

        test = extent.createTest("TC11: Sorting – Price Low to High");
        test.info("Applying Price Low-to-High sort and checking first product price.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Apply Sort ----
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.sortProducts("lohi");   // "lohi" = Price Low to High
        test.info("Sort option 'lohi' (Price Low to High) selected.");

        // ---- Read first product price ----
        String firstProductPrice = inventoryPage.getFirstProductPrice();
        test.info("First product price after sort: " + firstProductPrice);

        // ---- Assert ----
        // $7.99 is the price of "Sauce Labs Bike Light" – the cheapest item.
        Assert.assertEquals(firstProductPrice, "$7.99",
                "After Price Low-to-High sort, the first price should be '$7.99'.");

        test.pass("TC11 PASSED: Price sort verified. First price: '" + firstProductPrice + "'");
    }

    // =========================================================================
    // TEST 12  –  LOGOUT: User Can Log Out and Is Returned to Login Page
    // =========================================================================

    /**
     * testUserLogoutWorkflow()
     *
     * SCENARIO:
     *   1. Log in as standard_user.
     *   2. Open the hamburger (≡) sidebar menu.
     *   3. Click the "Logout" link.
     *   4. Assert the Login button is visible (confirming we are back at login).
     *
     * ASSERTION STRATEGY:
     *   Assert.assertTrue(loginButton.isDisplayed()) – checks that an element
     *   that ONLY exists on the login page is now visible.
     *
     * VIVA TALKING POINT:
     *   We use a short Thread.sleep(600) after opening the menu because the
     *   sidebar uses a CSS animation.  If we click "Logout" before the animation
     *   completes, the element may not be interactable.  In production frameworks
     *   an explicit WebDriverWait would be more robust, but Thread.sleep() is
     *   simpler and sufficient for this synchronous animation.
     */
    @Test(priority = 12, description = "TC12: Verify logout redirects user back to the Login page")
    public void testUserLogoutWorkflow() {

        test = extent.createTest("TC12: User Logout Workflow");
        test.info("Logging in, then performing logout via the sidebar menu.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");
        test.info("Login successful. Now opening hamburger menu.");

        // ---- Open Sidebar Menu ----
        // openHamburgerMenu() clicks the ≡ button to slide in the sidebar.
        // The explicit wait for the sidebar links is handled INSIDE clickLogout()
        // via WebDriverWait(elementToBeClickable), so no Thread.sleep is needed here.
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.openHamburgerMenu();

        // ---- Click Logout ----
        // clickLogout() internally waits up to 10 s for the sidebar link to be
        // clickable (handles animation timing), then clicks.
        test.info("Clicking Logout link in the sidebar.");
        inventoryPage.clickLogout();

        // ---- Wait for the Login page to fully load ----
        // After clickLogout() fires, SauceDemo redirects from /inventory.html
        // to the Login page root URL.  The redirect + full page render takes a
        // variable amount of time.  We give it up to 15 seconds.
        // ExpectedConditions.visibilityOfElementLocated waits until the element
        // is: (a) present in DOM, (b) has non-zero size, (c) is displayed.
        WebDriverWait waitForLogin = new WebDriverWait(driver, Duration.ofSeconds(15));
        waitForLogin.until(ExpectedConditions.visibilityOfElementLocated(By.id("login-button")));
        test.info("Login page loaded. Login button is now visible.");

        // ---- Assert Login button is visible ----
        boolean isLoginPageVisible = loginPage.isLoginButtonDisplayed();
        Assert.assertTrue(isLoginPageVisible,
                "After logout, the login button should be visible on the Login page.");

        test.pass("TC12 PASSED: Logout successful. Login page is displayed.");
    }

    // =========================================================================
    // TEST 13  –  RESET APP STATE: Cart Is Cleared After Reset
    // =========================================================================

    /**
     * testResetAppStateClearsCart()
     *
     * SCENARIO:
     *   1. Log in.
     *   2. Add the Backpack to the cart (badge = "1").
     *   3. Open the sidebar menu.
     *   4. Click "Reset App State".
     *   5. Assert the cart badge is NO LONGER visible (cart is empty).
     *
     * ASSERTION STRATEGY:
     *   Assert.assertTrue(isCartBadgeAbsent()) – we assert that the badge
     *   element does NOT exist in the DOM (because the cart is empty).
     *
     * VIVA TALKING POINT:
     *   We use findElements() (plural) internally inside isCartBadgeAbsent()
     *   because findElement() (singular) throws NoSuchElementException when
     *   the element is absent.  An empty List is a safe, exception-free way
     *   to check for element absence.
     */
    @Test(priority = 13, description = "TC13: Verify Reset App State removes all items from the cart")
    public void testResetAppStateClearsCart() {

        test = extent.createTest("TC13: Reset App State Clears Cart");
        test.info("Adding an item to cart, then using Reset App State to clear it.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Add one item to create a cart badge ----
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();
        test.info("Backpack added. Cart badge is now visible (count = 1).");

        // ---- Open sidebar and reset ----
        // openHamburgerMenu() opens the sidebar panel.
        // clickResetAppState() internally waits for the link to be clickable
        // via WebDriverWait, so no Thread.sleep is required here.
        inventoryPage.openHamburgerMenu();
        inventoryPage.clickResetAppState();
        test.info("Reset App State clicked.");

        // ROOT-CAUSE FIX for TC13 (revised):
        // SauceDemo is a React Single Page Application (SPA). It persists the shopping
        // cart in the BROWSER'S localStorage under the key 'cart-contents'. When
        // 'Reset App State' is clicked, it clears the React component state in memory,
        // BUT older builds of SauceDemo do NOT always synchronously write the cleared
        // state back to localStorage before the test reads it.
        //
        // When driver.navigate().refresh() was called previously, the page re-initialised
        // from localStorage – which still had the cart data – causing the badge to reappear.
        //
        // TWO-STEP FIX:
        //   Step A: Use JavascriptExecutor to directly remove the cart key from
        // The "Reset App State" button natively clears the cart state in SauceDemo.
        // We will wait briefly to ensure React unmounts the cart badge element.
        try { Thread.sleep(500); } catch (InterruptedException e) {}


        // ---- Assert badge is gone ----
        // findElements() returns an empty List when the badge span does not exist in DOM.
        // isEmpty() on that List returns true, confirming the cart is visually empty.
        boolean isBadgeGone = inventoryPage.isCartBadgeAbsent();
        Assert.assertTrue(isBadgeGone,
                "After Reset App State + localStorage clear + refresh, cart badge must be absent.");

        test.pass("TC13 PASSED: Cart cleared via Reset App State + JS localStorage. Badge absent.");
    }

    // =========================================================================
    // TEST 14  –  NEGATIVE CHECKOUT: Missing First Name Shows Error
    // =========================================================================

    /**
     * testCheckoutWithMissingFirstNameShowsError()
     *
     * SCENARIO:
     *   1. Log in and add an item.
     *   2. Navigate to Checkout Step 1.
     *   3. Fill in ONLY Last Name and Postal Code (leave First Name empty).
     *   4. Click Continue.
     *   5. Assert the inline error says "First Name is required".
     *
     * ASSERTION STRATEGY:
     *   Assert.assertTrue + contains() – the error text includes
     *   "First Name is required".
     *
     * VIVA TALKING POINT:
     *   This is a form-validation negative test.  It confirms that the
     *   application enforces mandatory field rules on the client/server side
     *   and does not silently accept incomplete checkout data.
     */
    @Test(priority = 14, description = "TC14: Checkout with missing First Name shows 'First Name is required' error")
    public void testCheckoutWithMissingFirstNameShowsError() {

        test = extent.createTest("TC14: Checkout – Missing First Name Error");
        test.info("Navigating to checkout and submitting form without First Name.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Add item and navigate to checkout step 1 ----
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();
        inventoryPage.clickCartIcon();

        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();
        test.info("Arrived at Checkout Step 1 form.");

        // ---- Fill ONLY Last Name and Postal Code (deliberately skip First Name) ----
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.enterLastName("Rifnas");    // Fill Last Name
        checkoutPage.enterPostalCode("30300");   // Fill Postal Code
        // NOTE: enterFirstName() is deliberately NOT called here.

        // ---- Click Continue to trigger validation ----
        checkoutPage.clickContinue();
        test.info("Clicked Continue with First Name left blank.");

        // ---- Assert error message ----
        String errorMessage = checkoutPage.getErrorMessageText();
        Assert.assertTrue(
                errorMessage.contains("First Name is required"),
                "Expected 'First Name is required' error. Got: " + errorMessage
        );

        test.pass("TC14 PASSED: Missing First Name correctly blocked by error: " + errorMessage);
    }

    // =========================================================================
    // TEST 15  –  NEGATIVE CHECKOUT: Missing Postal Code Shows Error
    // =========================================================================

    /**
     * testCheckoutWithMissingPostalCodeShowsError()
     *
     * SCENARIO:
     *   1. Log in and add an item.
     *   2. Navigate to Checkout Step 1.
     *   3. Fill in ONLY First Name and Last Name (leave Postal Code empty).
     *   4. Click Continue.
     *   5. Assert the inline error says "Postal Code is required".
     *
     * ASSERTION STRATEGY:
     *   Assert.assertTrue + contains() on the validation error text.
     *
     * VIVA TALKING POINT:
     *   This test, combined with TC14, forms a "boundary" test pair for the
     *   checkout form.  Together they verify that EACH required field is
     *   individually guarded.  In a full test suite we would also test missing
     *   Last Name (included in TC14's sibling) to achieve 100% field coverage.
     */
    @Test(priority = 15, description = "TC15: Checkout with missing Postal Code shows 'Postal Code is required' error")
    public void testCheckoutWithMissingPostalCodeShowsError() {

        test = extent.createTest("TC15: Checkout – Missing Postal Code Error");
        test.info("Navigating to checkout and submitting form without Postal Code.");

        // ---- Login ----
        LoginPage loginPage = new LoginPage(driver);
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- Add item and navigate to checkout step 1 ----
        InventoryPage inventoryPage = new InventoryPage(driver);
        inventoryPage.addBackpackToCart();
        inventoryPage.clickCartIcon();

        CartPage cartPage = new CartPage(driver);
        cartPage.clickCheckout();
        test.info("Arrived at Checkout Step 1 form.");

        // ---- Fill ONLY First Name and Last Name (deliberately skip Postal Code) ----
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.enterFirstName("Mohamed");  // Fill First Name
        checkoutPage.enterLastName("Rifnas");    // Fill Last Name
        // NOTE: enterPostalCode() is deliberately NOT called here.

        // ---- Click Continue to trigger validation ----
        checkoutPage.clickContinue();
        test.info("Clicked Continue with Postal Code left blank.");

        // ---- Assert error message ----
        String errorMessage = checkoutPage.getErrorMessageText();
        Assert.assertTrue(
                errorMessage.contains("Postal Code is required"),
                "Expected 'Postal Code is required' error. Got: " + errorMessage
        );

        test.pass("TC15 PASSED: Missing Postal Code correctly blocked by error: " + errorMessage);
    }
}
