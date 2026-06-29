package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage.java  –  com.saucedemo.pages package
 *
 * PURPOSE:
 *   This class is the Page Object Model (POM) representation of the
 *   SauceDemo Login Page (https://www.saucedemo.com).
 *
 * PAGE OBJECT MODEL (POM) EXPLAINED:
 *   In POM, each web page of the application has a corresponding Java class.
 *   That class holds:
 *     (a) LOCATORS  – How to find the elements on the page (By.id, By.cssSelector, etc.)
 *     (b) ACTIONS   – Methods that interact with those elements (type text, click buttons)
 *     (c) GETTERS   – Methods that READ data from the page (error messages, page titles)
 *
 *   Test classes NEVER use driver.findElement() directly; they always call
 *   methods on Page Objects.  This separation means that if the UI changes
 *   (e.g., the ID of the login button changes), we fix ONE line in LoginPage.java
 *   instead of hunting through every test file.
 *
 * PAGE STRUCTURE (HTML elements we interact with):
 *   - Username input field  : <input id="user-name">
 *   - Password input field  : <input id="password">
 *   - Login submit button   : <input id="login-button">
 *   - Error message label   : <h3 data-test="error"> (appears on failed login)
 */
public class LoginPage {

    // The WebDriver reference injected via the constructor.
    // We keep it private because nothing outside this class should drive the browser directly.
    private WebDriver driver;

    // =========================================================================
    // ELEMENT LOCATORS
    // By objects describe HOW to locate an element in the DOM.
    // We declare them as class fields (not inside methods) so every method
    // in this class can reference them without re-declaring.
    // =========================================================================

    // Locates the username text input using its unique HTML id attribute.
    private By txtUsername = By.id("user-name");

    // Locates the password text input using its unique HTML id attribute.
    private By txtPassword = By.id("password");

    // Locates the "Login" submit button using its unique HTML id attribute.
    private By btnLogin = By.id("login-button");

    // Locates the error message banner that appears when login fails.
    // We use a CSS selector with an attribute selector [data-test='error']
    // because the element is an <h3> tag with a custom data attribute.
    private By lblErrorMessage = By.cssSelector("h3[data-test='error']");

    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * LoginPage(WebDriver driver)
     *
     * The constructor receives the live WebDriver instance from the calling
     * test class and stores it.  This is called "Constructor Injection" –
     * the dependency (driver) is injected from outside rather than created here.
     *
     * Usage in a test:  LoginPage loginPage = new LoginPage(driver);
     *
     * @param driver  The active WebDriver session managed by BaseTest.
     */
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // =========================================================================
    // ACTION METHODS
    // =========================================================================

    /**
     * enterUsername(String username)
     *
     * Finds the username input field and types the given string into it.
     * sendKeys() simulates keyboard input character by character.
     *
     * @param username  The username string to type (e.g., "standard_user").
     */
    public void enterUsername(String username) {
        // Locate the username field via the By.id locator defined above.
        // sendKeys() types the provided text into the field.
        driver.findElement(txtUsername).sendKeys(username);
    }

    /**
     * enterPassword(String password)
     *
     * Finds the password input field and types the given string into it.
     * The field masks the text visually but the interaction is identical.
     *
     * @param password  The password string to type (e.g., "secret_sauce").
     */
    public void enterPassword(String password) {
        driver.findElement(txtPassword).sendKeys(password);
    }

    /**
     * clickLoginButton()
     *
     * Simulates a mouse click on the "Login" submit button, which triggers
     * the browser to POST the form credentials to the server.
     */
    public void clickLoginButton() {
        driver.findElement(btnLogin).click();
    }

    /**
     * executeLoginWorkflow(String username, String password)
     *
     * A convenience "composite" method that performs the complete login
     * sequence in one call: type username → type password → click Login.
     *
     * Most tests call this single method instead of calling the three
     * individual methods above separately, keeping test code concise.
     *
     * @param username  The username credential (e.g., "standard_user").
     * @param password  The password credential (e.g., "secret_sauce").
     */
    public void executeLoginWorkflow(String username, String password) {
        // Step 1: Type into the username field.
        driver.findElement(txtUsername).sendKeys(username);

        // Step 2: Type into the password field.
        driver.findElement(txtPassword).sendKeys(password);

        // Step 3: Submit the form by clicking the Login button.
        driver.findElement(btnLogin).click();
    }

    // =========================================================================
    // GETTER / VERIFICATION METHODS
    // =========================================================================

    /**
     * getErrorMessageText()
     *
     * Reads and returns the text content of the error message banner.
     * This banner only appears when login fails (e.g., wrong credentials,
     * locked-out user, empty fields).  Test assertions compare this
     * returned text against the expected error string.
     *
     * Example return values:
     *   "Epic sadface: Username is required"
     *   "Epic sadface: Password is required"
     *   "Epic sadface: Sorry, this user has been locked out."
     *   "Epic sadface: Username and password do not match any user in this service"
     *
     * @return The visible error message text as a String.
     */
    public String getErrorMessageText() {
        // getText() extracts the visible inner text of the matched element.
        return driver.findElement(lblErrorMessage).getText();
    }

    /**
     * isLoginButtonDisplayed()
     *
     * Returns true if the Login button is currently visible on the page.
     * Used after a logout workflow to confirm the user was taken back to
     * the login page.
     *
     * @return true if the button is displayed, false otherwise.
     */
    public boolean isLoginButtonDisplayed() {
        return driver.findElement(btnLogin).isDisplayed();
    }
}
