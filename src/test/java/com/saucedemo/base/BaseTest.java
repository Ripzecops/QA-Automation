package com.saucedemo.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.saucedemo.config.ConfigReader;
import com.saucedemo.utils.ExtentReportManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;

import java.time.Duration;

/**
 * BaseTest.java  –  com.saucedemo.base package
 *
 * PURPOSE:
 *   BaseTest is the parent superclass for ALL test classes in this framework.
 *   Every test class (AuthenticationTests, E2EShoppingTests) extends this class
 *   via Java inheritance ("extends BaseTest").
 *
 * RESPONSIBILITIES:
 *   1. Read runtime configuration values (URL, wait times) from config.properties.
 *   2. Initialise the ExtentReports singleton before the suite starts.
 *   3. Launch a fresh ChromeDriver before every single test method.
 *   4. Navigate the browser to the SauceDemo URL before every test.
 *   5. Close and quit the browser after every test to free system memory.
 *   6. Flush (save) the HTML report to disk once after the entire suite finishes.
 *
 * DESIGN PATTERN:
 *   This is the "Template Method" pattern – the parent class defines the
 *   setUp/tearDown skeleton, and child test classes simply write the actual
 *   test logic inside @Test methods.
 *
 * TESTNG LIFECYCLE HOOKS (execution order):
 *   @BeforeSuite   → runs ONCE before any test in the suite
 *   @BeforeMethod  → runs ONCE before EACH individual @Test method
 *   @AfterMethod   → runs ONCE after  EACH individual @Test method
 *   @AfterSuite    → runs ONCE after  ALL tests in the suite have finished
 */
public class BaseTest {

    // 'protected' means this field is visible to BaseTest AND all child classes.
    // WebDriver is the core Selenium interface – ChromeDriver implements it.
    protected WebDriver driver;

    // 'static' + 'protected': shared across all test instances in the JVM.
    // ConfigReader loads config.properties once for the whole suite.
    protected static ConfigReader config;

    // The single ExtentReports engine – shared so all tests log to one report.
    protected static ExtentReports extent;

    // ExtentTest represents ONE test entry inside the HTML report.
    // Each @Test method creates its own ExtentTest node via extent.createTest().
    protected ExtentTest test;

    // =========================================================================
    // SUITE-LEVEL SETUP  –  Runs ONE time before the very first test
    // =========================================================================

    /**
     * setupSuite()
     *
     * Called automatically by TestNG once before any test starts.
     * We initialise the config reader (so properties are available) and
     * create the ExtentReports singleton (so the HTML report is ready to
     * receive entries).
     */
    @BeforeSuite
    public void setupSuite() {
        // Create the ConfigReader which loads config.properties into memory.
        config = new ConfigReader();

        // Get (or create) the single ExtentReports instance.
        extent = ExtentReportManager.getInstance();
    }

    // =========================================================================
    // METHOD-LEVEL SETUP  –  Runs before EACH @Test method
    // =========================================================================

    /**
     * setupDriver()
     *
     * Called automatically before every single @Test method.
     * Creates a brand-new ChromeDriver session, maximises the window,
     * applies the implicit wait, and navigates to the base URL.
     *
     * WHY a fresh driver per test?
     *   Test isolation – no test should depend on leftover state (cookies,
     *   session data, cart contents) from a previous test.
     */
    @BeforeMethod
    public void setupDriver() {
        // ChromeOptions lets us configure how Chrome launches.
        ChromeOptions options = new ChromeOptions();

        // '--no-sandbox' and '--disable-dev-shm-usage' are standard flags
        // that prevent Chrome from crashing in restricted CI/CD environments.
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        // Selenium 4.21 includes WebDriverManager internally, so ChromeDriver()
        // automatically locates the matching chromedriver binary.
        driver = new ChromeDriver(options);

        // Maximise the browser window so all elements are fully visible.
        driver.manage().window().maximize();

        // IMPLICIT WAIT: Tells Selenium to wait UP TO this many seconds
        // for an element to appear in the DOM before throwing NoSuchElementException.
        // We read the value from config.properties (key = "implicitWait").
        int implicitWaitSeconds = Integer.parseInt(config.getProperty("implicitWait"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSeconds));

        // Navigate the browser to the SauceDemo application URL.
        // The URL is read from config.properties (key = "url").
        driver.get(config.getProperty("url"));
    }

    // =========================================================================
    // METHOD-LEVEL TEARDOWN  –  Runs after EACH @Test method
    // =========================================================================

    /**
     * teardownDriver()
     *
     * Called automatically after every @Test method, whether it passed or failed.
     * driver.quit() closes ALL browser windows opened by this driver session
     * AND terminates the ChromeDriver process to free system resources.
     *
     * The null-check prevents a NullPointerException if setupDriver() itself
     * failed to create the driver object.
     */
    @AfterMethod
    public void teardownDriver(org.testng.ITestResult result) {
        if (result.getStatus() == org.testng.ITestResult.SUCCESS) {
            System.out.println("Test " + result.getMethod().getMethodName() + " run successfully");
        }
        if (driver != null) {
            // quit() is preferred over close() because quit() also kills the
            // underlying chromedriver process, preventing memory leaks.
            driver.quit();
        }
    }

    // =========================================================================
    // SUITE-LEVEL TEARDOWN  –  Runs ONE time after the very last test
    // =========================================================================

    /**
     * flushSuite()
     *
     * Called automatically once after ALL tests have finished running.
     * extent.flush() writes the accumulated test results to disk as
     * target/ExtentReport.html.  Without this call, the HTML file would
     * be empty (0 bytes) because results are buffered in memory during the run.
     */
    @AfterSuite
    public void flushSuite() {
        if (extent != null) {
            // Serialise the in-memory test results to the HTML report file.
            extent.flush();
        }
    }
}
