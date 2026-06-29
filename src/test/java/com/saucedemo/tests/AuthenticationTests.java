package com.saucedemo.tests;

import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.InventoryPage;
import com.saucedemo.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * AuthenticationTests.java  –  com.saucedemo.tests package
 *
 * PURPOSE:
 *   This class contains all TestNG test methods that validate the LOGIN
 *   functionality of the SauceDemo application – both positive (valid
 *   credentials) and negative (invalid/locked/empty credentials) scenarios.
 *
 * INHERITANCE:
 *   This class extends BaseTest.  That means TestNG automatically executes
 *   BaseTest's @BeforeSuite / @BeforeMethod / @AfterMethod / @AfterSuite
 *   hooks around every @Test method defined here.  The 'driver', 'config',
 *   'extent', and 'test' fields are all inherited from BaseTest.
 *
 * SAUCEDEMO TEST USERS (built-in accounts):
 *   standard_user     / secret_sauce  → normal login, full access
 *   locked_out_user   / secret_sauce  → login blocked by admin
 *   problem_user      / secret_sauce  → some UI elements are broken
 *   performance_glitch_user / secret_sauce → slow login response
 *
 * TEST COVERAGE (5 tests in this class):
 *   Test 01 – Positive: valid credentials → lands on Products page
 *   Test 02 – Negative: locked_out_user → error shown
 *   Test 03 – Negative: empty username  → error shown
 *   Test 04 – Negative: empty password  → error shown
 *   Test 05 – Negative: completely invalid credentials → error shown
 */
public class AuthenticationTests extends BaseTest {

    // =========================================================================
    // TEST 01  –  POSITIVE: Successful Login with Valid Credentials
    // =========================================================================

    /**
     * verifySuccessfulLoginWithValidCredentials()
     *
     * SCENARIO:
     *   A registered, active user ("standard_user") provides correct
     *   credentials.  The expected outcome is a successful redirect to the
     *   Inventory / Products page.
     *
     * ASSERTION STRATEGY:
     *   After login, we read the page header text via InventoryPage and assert
     *   it equals "Products" – the title shown only on a successful login landing.
     *
     * VIVA TALKING POINT:
     *   We use Assert.assertEquals(actual, expected) here because we want an
     *   EXACT match.  If the title were "Product" or blank, the assertion fails.
     */
    @Test(priority = 1, description = "TC01: Verify successful login with valid standard_user credentials")
    public void verifySuccessfulLoginWithValidCredentials() {

        // Create a named entry in the ExtentReport HTML dashboard for this test.
        test = extent.createTest("TC01: Successful Login – Valid Credentials");

        // Log an informational step to the report before executing.
        test.info("Launching login workflow with valid credentials: standard_user / secret_sauce");

        // ---- ARRANGE: Create the LoginPage object with the live driver. ----
        // At this point the browser is already on https://www.saucedemo.com
        // because BaseTest.setupDriver() called driver.get(url) before this test.
        LoginPage loginPage = new LoginPage(driver);

        // ---- ACT: Perform the login action. ----
        // executeLoginWorkflow() types username, types password, and clicks Login.
        loginPage.executeLoginWorkflow("standard_user", "secret_sauce");

        // ---- ASSERT: Verify the outcome. ----
        // After a successful login, the browser is on the Inventory page.
        // We construct the InventoryPage object and read the page title.
        InventoryPage inventoryPage = new InventoryPage(driver);
        String actualTitle = inventoryPage.getHeaderTitleText();

        // Assert that the page heading is exactly "Products".
        // If this assertion fails, TestNG marks the test as FAILED.
        Assert.assertEquals(actualTitle, "Products",
                "Expected inventory page title to be 'Products' after successful login.");

        // Log a PASS event in the report dashboard.
        test.pass("TC01 PASSED: Successfully logged in. Inventory page title verified as 'Products'.");
    }

    // =========================================================================
    // TEST 02  –  NEGATIVE: Login Rejected for Locked-Out User
    // =========================================================================

    /**
     * verifyLockedOutUserIsRejected()
     *
     * SCENARIO:
     *   An administrator has locked the "locked_out_user" account.
     *   When this user attempts to log in with valid credentials, the system
     *   should reject the login and display a specific error message.
     *
     * ASSERTION STRATEGY:
     *   We use Assert.assertTrue(condition) with String.contains() because the
     *   full error message includes a prefix ("Epic sadface: ") which we don't
     *   need to match exactly – we only care that the key part is present.
     *
     * VIVA TALKING POINT:
     *   contains() is preferred here over equals() because SauceDemo prepends
     *   "Epic sadface: " to all error messages, and contains() is robust to
     *   minor prefix changes.
     */
    @Test(priority = 2, description = "TC02: Verify locked_out_user is rejected with a clear error message")
    public void verifyLockedOutUserIsRejected() {

        test = extent.createTest("TC02: Locked-Out User Login Rejection");
        test.info("Attempting login with locked_out_user account to verify rejection.");

        // ---- ARRANGE ----
        LoginPage loginPage = new LoginPage(driver);

        // ---- ACT ----
        // locked_out_user has the correct password but the account is blocked.
        loginPage.executeLoginWorkflow("locked_out_user", "secret_sauce");

        // ---- ASSERT ----
        // Read the error banner text from the page.
        String actualErrorMessage = loginPage.getErrorMessageText();

        // Assert the error message contains the expected rejection phrase.
        Assert.assertTrue(
                actualErrorMessage.contains("Sorry, this user has been locked out."),
                "Expected a 'locked out' error message but got: " + actualErrorMessage
        );

        test.pass("TC02 PASSED: Locked-out user correctly rejected. Error message verified: "
                + actualErrorMessage);
    }

    // =========================================================================
    // TEST 03  –  NEGATIVE: Login Rejected When Username Field is Empty
    // =========================================================================

    /**
     * verifyEmptyUsernameShowsError()
     *
     * SCENARIO:
     *   A user accidentally leaves the username field blank and enters only
     *   the password before clicking Login.  The system should NOT proceed and
     *   must display a validation error asking for the username.
     *
     * ASSERTION STRATEGY:
     *   Assert.assertTrue + contains() verifies the error message text includes
     *   "Username is required" without worrying about the surrounding text.
     */
    @Test(priority = 3, description = "TC03: Verify empty username field triggers a validation error")
    public void verifyEmptyUsernameShowsError() {

        test = extent.createTest("TC03: Empty Username Validation");
        test.info("Submitting login form with an empty username field.");

        // ---- ARRANGE ----
        LoginPage loginPage = new LoginPage(driver);

        // ---- ACT ----
        // Passing an empty string "" simulates leaving the username field blank.
        loginPage.executeLoginWorkflow("", "secret_sauce");

        // ---- ASSERT ----
        String actualErrorMessage = loginPage.getErrorMessageText();
        Assert.assertTrue(
                actualErrorMessage.contains("Username is required"),
                "Expected 'Username is required' error but got: " + actualErrorMessage
        );

        test.pass("TC03 PASSED: Empty username correctly triggered error: " + actualErrorMessage);
    }

    // =========================================================================
    // TEST 04  –  NEGATIVE: Login Rejected When Password Field is Empty
    // =========================================================================

    /**
     * verifyEmptyPasswordShowsError()
     *
     * SCENARIO:
     *   A user enters a valid username but leaves the password field blank.
     *   The system should display a validation error for the missing password.
     *
     * ASSERTION STRATEGY:
     *   Same assertTrue + contains() pattern used for empty username test.
     */
    @Test(priority = 4, description = "TC04: Verify empty password field triggers a validation error")
    public void verifyEmptyPasswordShowsError() {

        test = extent.createTest("TC04: Empty Password Validation");
        test.info("Submitting login form with an empty password field.");

        // ---- ARRANGE ----
        LoginPage loginPage = new LoginPage(driver);

        // ---- ACT ----
        // Valid username, but password is empty string "".
        loginPage.executeLoginWorkflow("standard_user", "");

        // ---- ASSERT ----
        String actualErrorMessage = loginPage.getErrorMessageText();
        Assert.assertTrue(
                actualErrorMessage.contains("Password is required"),
                "Expected 'Password is required' error but got: " + actualErrorMessage
        );

        test.pass("TC04 PASSED: Empty password correctly triggered error: " + actualErrorMessage);
    }

    // =========================================================================
    // TEST 05  –  NEGATIVE: Login Rejected with Completely Invalid Credentials
    // =========================================================================

    /**
     * verifyInvalidCredentialsAreRejected()
     *
     * SCENARIO:
     *   A user who does not exist in the system attempts to log in with a
     *   fabricated username and password.  The system should reject the login
     *   and display a "credentials do not match" error.
     *
     * ASSERTION STRATEGY:
     *   Assert.assertTrue + contains() on the unique phrase in the error message.
     *
     * VIVA TALKING POINT:
     *   This test covers the "unauthorised access attempt" scenario.  In a
     *   real system, we would also verify no session cookie was created.
     */
    @Test(priority = 5, description = "TC05: Verify completely invalid credentials are rejected")
    public void verifyInvalidCredentialsAreRejected() {

        test = extent.createTest("TC05: Invalid Credentials Rejection");
        test.info("Attempting login with a non-existent username and wrong password.");

        // ---- ARRANGE ----
        LoginPage loginPage = new LoginPage(driver);

        // ---- ACT ----
        // Both username and password are fabricated / do not exist in the system.
        loginPage.executeLoginWorkflow("hacker_user_xyz", "wrong_password_123");

        // ---- ASSERT ----
        String actualErrorMessage = loginPage.getErrorMessageText();
        Assert.assertTrue(
                actualErrorMessage.contains("Username and password do not match any user"),
                "Expected credentials-mismatch error but got: " + actualErrorMessage
        );

        test.pass("TC05 PASSED: Invalid credentials correctly rejected. Error: " + actualErrorMessage);
    }
}
