package com.saucedemo.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

/**
 * ExtentReportManager.java  –  com.saucedemo.utils package
 *
 * PURPOSE:
 *   This class is responsible for creating, configuring, and returning the
 *   single shared ExtentReports instance used throughout the entire test run.
 *
 * DESIGN PATTERN  –  Singleton:
 *   A Singleton ensures only ONE ExtentReports object exists for the whole
 *   suite.  If we created a new instance per test class, we would get
 *   separate, incomplete HTML report files instead of one consolidated report.
 *
 *   The pattern works as follows:
 *     1. The private static field 'extent' starts as null.
 *     2. The first call to getInstance() creates and configures the object.
 *     3. Every subsequent call returns the already-created object.
 *
 * HOW IT WORKS WITH EXTENTREPORTS:
 *   ExtentReports     = the main engine that collects all test results.
 *   ExtentSparkReporter = the HTML "printer" that converts results into a
 *                         beautiful dashboard saved to target/ExtentReport.html.
 */
public class ExtentReportManager {

    // The single shared instance – 'static' means it belongs to the CLASS,
    // not to any particular object.  It persists for the entire JVM lifetime.
    private static ExtentReports extent;

    /**
     * getInstance()  –  The Singleton access method.
     *
     * Called once from BaseTest's @BeforeSuite hook.  Returns the fully
     * configured ExtentReports engine ready to receive test results.
     *
     * @return the single shared ExtentReports instance.
     */
    public static ExtentReports getInstance() {

        // Guard clause: only initialise the object the very first time.
        // If 'extent' is not null, the object already exists, so we skip
        // the configuration block and jump straight to the return statement.
        if (extent == null) {

            // ---- Step 1: Configure the HTML Reporter ----
            // ExtentSparkReporter decides WHERE to write the HTML file and
            // what the page title / report name should say.
            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter("target/surefire-reports/index.html");

            // The document title appears in the browser's tab bar.
            sparkReporter.config().setDocumentTitle("SauceDemo Test Execution Assessment Summary");

            // The report name appears as a large heading inside the HTML page.
            sparkReporter.config().setReportName("SauceDemo E-Commerce Complete Test Run");

            // ---- Step 2: Create the Core Engine ----
            extent = new ExtentReports();

            // Attach our configured HTML reporter so the engine knows where
            // to send the results when extent.flush() is called.
            extent.attachReporter(sparkReporter);

            // ---- Step 3: Add Environment Metadata ----
            // These key-value pairs appear in the "Environment" section of
            // the HTML report – useful for tracing which machine / build ran.
            extent.setSystemInfo("Application Under Test", "SauceDemo (https://www.saucedemo.com)");
            extent.setSystemInfo("Automation Engineer", "Assessment Candidate");
            extent.setSystemInfo("Framework", "Selenium WebDriver 4.21.0 + TestNG 7.10.2 POM");
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
        }

        // Return the (now definitely initialised) shared instance.
        return extent;
    }
}
