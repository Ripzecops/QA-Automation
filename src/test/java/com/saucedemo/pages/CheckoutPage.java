package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.JavascriptExecutor;
import java.time.Duration;

public class CheckoutPage {

    private WebDriver driver;

    private By txtFirstName  = By.id("first-name");
    private By txtLastName   = By.id("last-name");
    private By txtPostalCode = By.id("postal-code");
    private By btnContinue   = By.id("continue");
    private By lblErrorMessage = By.cssSelector("h3[data-test='error']");

    public CheckoutPage(WebDriver driver) {
        this.driver = driver;
    }

    private void setReactInputValue(WebElement element, String value) {
        String script = 
            "let input = arguments[0];" +
            "let lastValue = input.value;" +
            "input.value = arguments[1];" +
            "let event = new Event('input', { bubbles: true });" +
            "event.simulated = true;" +
            "let tracker = input._valueTracker;" +
            "if (tracker) { tracker.setValue(lastValue); }" +
            "input.dispatchEvent(event);";
        ((JavascriptExecutor) driver).executeScript(script, element, value);
    }

    public void enterFirstName(String firstName) {
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(txtFirstName));
        setReactInputValue(field, firstName);
    }

    public void enterLastName(String lastName) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(txtLastName));
        setReactInputValue(field, lastName);
    }

    public void enterPostalCode(String postalCode) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPostalCode));
        setReactInputValue(field, postalCode);
    }

    public void clickContinue() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(btnContinue));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueBtn);
    }

    public void fillCheckoutFormAndContinue(String firstName, String lastName, String postalCode) {
        try { Thread.sleep(500); } catch (InterruptedException e) {}
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        
        WebElement firstNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(txtFirstName));
        setReactInputValue(firstNameField, firstName);

        WebElement lastNameField = wait.until(ExpectedConditions.visibilityOfElementLocated(txtLastName));
        setReactInputValue(lastNameField, lastName);

        WebElement postalField = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPostalCode));
        setReactInputValue(postalField, postalCode);

        WebElement continueBtn = wait.until(ExpectedConditions.elementToBeClickable(btnContinue));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", continueBtn);
    }

    public String getErrorMessageText() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
        return wait.until(ExpectedConditions.visibilityOfElementLocated(lblErrorMessage)).getText();
    }
}
