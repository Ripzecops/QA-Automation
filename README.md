# SauceDemo Test Automation Framework

A Selenium WebDriver Page Object Model (POM) framework built with Java 17, TestNG, and ExtentReports to automate end-to-end testing of [https://www.saucedemo.com](https://www.saucedemo.com).

---

## Table of Contents
1. [Project Setup Steps](#1-project-setup-steps)
2. [Dependencies Used](#2-dependencies-used)
3. [How to Execute Tests](#3-how-to-execute-tests)
4. [Framework Structure](#4-framework-structure)
5. [Reporting Method](#5-reporting-method)
6. [Test Suite Overview](#6-test-suite-overview)

---

## 1. Project Setup Steps

### Prerequisites
| Tool | Version | Purpose |
|------|---------|---------|
| Java JDK | 17 | Compile and run the framework |
| Maven | 3.9+ (bundled with IntelliJ) | Dependency management and build |
| Google Chrome | Latest (149+) | Browser for test execution |
| ChromeDriver | Auto-managed by Selenium 4 | WebDriver bridge to Chrome |
| IntelliJ IDEA | Any recent version | IDE (optional, Maven is sufficient) |

> **Note**: Selenium 4.21.0 includes Selenium Manager which automatically downloads and manages the correct version of ChromeDriver. No manual ChromeDriver installation is required.

### Setup Instructions

**Step 1 — Clone / Open the Project**
```bash
# Open the project in IntelliJ IDEA:
# File → Open → Select /Users/<you>/IdeaProjects/SauceDemoAutomation
```

**Step 2 — Verify Java 17 is installed**
```bash
java -version
# Expected: openjdk 17.x.x
```

**Step 3 — Verify Maven is available**
```bash
# Using IntelliJ bundled Maven:
/Applications/IntelliJ\ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn -version
# Expected: Apache Maven 3.x.x
```

**Step 4 — Install Dependencies**
Maven downloads all dependencies automatically on first build from Maven Central:
```bash
JAVA_HOME=$(/usr/libexec/java_home -v 17) \
  "/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" \
  dependency:resolve -f pom.xml
```

**Step 5 — Verify configuration**
Open `src/test/resources/config.properties` and confirm:
```properties
url=https://www.saucedemo.com
browser=chrome
implicitWait=10
```

---

## 2. Dependencies Used

All dependencies are declared in [`pom.xml`](pom.xml).

| Dependency | Group ID | Artifact ID | Version | Purpose |
|---|---|---|---|---|
| Selenium WebDriver | `org.seleniumhq.selenium` | `selenium-java` | 4.21.0 | Core browser automation library |
| TestNG | `org.testng` | `testng` | 7.10.2 | Test runner, assertions, suite management |
| ExtentReports | `com.aventstack` | `extentreports` | 5.1.1 | HTML test execution reports |

### Build Plugins

| Plugin | Version | Purpose |
|---|---|---|
| `maven-surefire-plugin` | 3.2.5 | Executes TestNG XML suite during `mvn test` |
| `maven-compiler-plugin` | (default) | Compiles Java 17 source code |

### Why These Versions?
- **Selenium 4.21.0**: Latest stable release. Includes Selenium Manager (auto ChromeDriver), W3C-compliant WebDriver protocol, and built-in support for `WebDriverWait` with `ExpectedConditions`.
- **TestNG 7.10.2**: Latest stable release. Supports `@BeforeSuite`, `@BeforeMethod`, `@AfterMethod`, priority-based test ordering, and native Surefire integration.
- **ExtentReports 5.1.1**: Latest stable release. Generates rich HTML reports with test status, logs, timestamps, and system info.

---

## 3. How to Execute Tests

### Full Suite Execution (Recommended)
```bash
JAVA_HOME=$(/usr/libexec/java_home -v 17) \
  "/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" \
  clean test -f pom.xml
```

### What `clean test` does:
1. `clean` — Deletes the `target/` directory (previous reports, compiled classes)
2. `test` — Compiles source, then Surefire invokes TestNG with `testng.xml`
3. TestNG executes all 15 tests sequentially (thread-count=1)
4. ExtentReports writes `target/surefire-reports/index.html`

### Compile Only (Without Executing)
```bash
JAVA_HOME=$(/usr/libexec/java_home -v 17) \
  "/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" \
  clean test-compile -f pom.xml
```

### Expected Console Output
```
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
[INFO] Total time: ~01:31 min
```

---

## 4. Framework Structure

```
SauceDemoAutomation/
│
├── pom.xml                          ← Maven config: dependencies, compiler settings, Surefire plugin
├── testng.xml                       ← TestNG suite definition: 2 test blocks, sequential execution
├── README.md                        ← This file
│
└── src/
    └── test/
        ├── java/
        │   └── com/saucedemo/
        │       │
        │       ├── base/
        │       │   └── BaseTest.java          ← WebDriver lifecycle (@BeforeMethod / @AfterMethod)
        │       │
        │       ├── config/
        │       │   └── ConfigReader.java      ← Reads config.properties into a Properties object
        │       │
        │       ├── reporting/
        │       │   └── ExtentReportManager.java ← Singleton ExtentReports instance
        │       │
        │       ├── pages/
        │       │   ├── LoginPage.java         ← Login form interactions and verifications
        │       │   ├── InventoryPage.java     ← Product listing, cart, sort, sidebar menu
        │       │   ├── CartPage.java          ← Cart review: item verification, checkout navigation
        │       │   ├── CheckoutPage.java      ← Checkout step-one: form fill + continue
        │       │   ├── OverviewPage.java      ← Checkout step-two: price totals + finish
        │       │   └── SuccessPage.java       ← Order confirmation page
        │       │
        │       └── tests/
        │           ├── AuthenticationTests.java  ← TC01–TC05: Login scenarios
        │           └── E2EShoppingTests.java     ← TC06–TC15: End-to-end shopping flows
        │
        └── resources/
            └── config.properties              ← Runtime config: URL, browser, waits
```

### Layer-by-Layer Explanation

#### `base/BaseTest.java`
The superclass for all test classes. Uses TestNG lifecycle annotations:
- `@BeforeSuite` — Initialises `ConfigReader` and `ExtentReports` once for the entire run
- `@BeforeMethod` — Creates a fresh `ChromeDriver` instance before every test
- `@AfterMethod` — Quits the driver and flushes the ExtentReport after every test

This ensures **test isolation**: each test starts with a clean browser session.

#### `config/ConfigReader.java`
Reads `src/test/resources/config.properties` using `java.util.Properties`. Provides `getProperty(String key)` to retrieve the URL, browser name, and implicit wait seconds. Centralises all environment configuration — changing the target URL requires editing only one file.

#### `reporting/ExtentReportManager.java`
Implements the **Singleton pattern** to ensure only one `ExtentReports` instance exists across all test classes. Configures the HTML reporter to write to `target/surefire-reports/index.html`. Every test calls `extent.createTest(name)` to log steps, and the instance is flushed in `@AfterMethod`.

#### `pages/` — Page Object Model
Each page class:
- Has a `WebDriver driver` field injected via constructor
- Declares all element locators as `private final By` fields at the top
- Exposes only **action methods** and **query methods** (no test logic)
- Uses `WebDriverWait` with `ExpectedConditions` for all page-transition interactions

#### `tests/` — Test Scripts
Test methods are annotated with `@Test(priority = N, description = "TC0N: ...")`. They:
1. Create page objects by passing `driver` (inherited from `BaseTest`)
2. Call page object methods to perform actions
3. Assert outcomes using `Assert.assertEquals` and `Assert.assertTrue`
4. Log each step to the ExtentReport via the `test` field

---

## 5. Reporting Method

### ExtentReports HTML Report
After every test run, an interactive HTML report is generated at:
```
target/surefire-reports/index.html
```
Open this file in any browser to view:
- Overall pass/fail dashboard with counts and pie chart
- Per-test execution timeline with timestamps
- Step-by-step info/pass/fail logs for each test
- System information (OS, Java version, browser)

### TestNG Surefire XML Reports
Raw XML reports are also generated at:
```
target/surefire-reports/
```
These follow the JUnit XML format and can be imported into CI/CD tools (Jenkins, GitHub Actions).

### Report Generation Flow
```
BaseTest.@BeforeSuite
    └── ExtentReportManager.getInstance()
            └── Creates ExtentReports → configures HtmlReporter → target/surefire-reports/index.html

Each @Test method
    └── extent.createTest("TC0N: ...")
            └── test.info() / test.pass() / test.fail()

BaseTest.@AfterMethod
    └── extent.flush()  ← writes all accumulated logs to disk
```

---

## 6. Test Suite Overview

| TC | Description | Type |
|---|---|---|
| TC01 | Valid login with `standard_user` | Positive |
| TC02 | Login with wrong password shows error | Negative |
| TC03 | Login with empty fields shows error | Negative |
| TC04 | Locked-out user is blocked with message | Negative |
| TC05 | Login page UI elements are present | UI Validation |
| TC06 | Single item — complete E2E checkout | E2E |
| TC07 | Multiple items — complete E2E checkout | E2E |
| TC08 | Cart item count persists across navigation | State Persistence |
| TC09 | Product sort: Name A to Z | Functional |
| TC10 | Product sort: Price Low to High | Functional |
| TC11 | Remove item from cart | Functional |
| TC12 | User logout returns to Login page | Functional |
| TC13 | Reset App State clears cart | Functional |
| TC14 | Checkout with missing First Name shows validation | Negative |
| TC15 | Checkout with empty cart shows error | Negative |

---

*Framework built and verified against Chrome 149 / Selenium 4.21.0 / TestNG 7.10.2 / Java 17*
