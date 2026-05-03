package com.ecommerce.base;

import com.ecommerce.config.DriverFactory;
import com.ecommerce.config.Platform;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

/**
 * BaseTest is the PARENT CLASS that every test class extends.
 *
 * ┌──────────────────────────────────────────────────────────────┐
 * │  WHY BaseTest?                                               │
 * │                                                              │
 * │  Every test needs: start driver → run test → stop driver.   │
 * │  Without BaseTest you'd copy-paste setup into 50 test files. │
 * │  With BaseTest: write it ONCE, inherit everywhere.           │
 * │                                                              │
 * │  ANALOGY: Like a template — all test classes "fill in"       │
 * │  only the @Test methods; setup/teardown come for free.       │
 * └──────────────────────────────────────────────────────────────┘
 *
 * TestNG EXECUTION ORDER (per test method):
 *   @BeforeMethod (setUp)
 *       ↓
 *   @Test  (the actual test in the subclass)
 *       ↓
 *   @AfterMethod (tearDown)  ← runs EVEN IF the test fails
 *
 * HOW PLATFORM PARAMETER FLOWS:
 *   testng.xml:  <parameter name="platform" value="android"/>
 *   BaseTest:    setUp(@Optional("web") String platformStr)
 *   DriverFactory: creates the right driver for that platform
 */
public class BaseTest {

    private static final Logger log = LogManager.getLogger(BaseTest.class);

    /**
     * @BeforeMethod — runs before EACH @Test method in the subclass.
     *
     * @Parameters({"platform"}) — injects the value from testng.xml.
     * @Optional("web")          — if no param provided, defaults to "web".
     *
     * @param platformStr  "web" | "android" | "ios" | "mobile_web"
     */
    @BeforeMethod
    @Parameters({"platform"})
    public void setUp(@Optional("web") String platformStr) {

        // Convert string → enum (uppercase + replace dash with underscore)
        // "mobile_web" → Platform.MOBILE_WEB
        Platform platform = Platform.valueOf(
            platformStr.toUpperCase().replace("-", "_")
        );

        log.info("═══════════════════════════════════════════");
        log.info("🚀 Setting up: {}", platform);

        switch (platform) {

            case WEB:
                // Creates ChromeDriver (or Firefox/Edge based on config)
                DriverFactory.initWebDriver();
                break;

            case ANDROID:
                // Creates AndroidDriver via UiAutomator2 + Appium
                DriverFactory.initMobileDriver(Platform.ANDROID);
                break;

            case IOS:
                // Creates IOSDriver via XCUITest + Appium
                DriverFactory.initMobileDriver(Platform.IOS);
                break;

            case MOBILE_WEB:
                // Creates AndroidDriver with browserName capability
                DriverFactory.initMobileDriver(Platform.MOBILE_WEB);
                break;
        }
    }

    /**
     * @AfterMethod — runs after EACH @Test method.
     * alwaysRun = true → runs even if @Test throws an exception.
     *
     * CRITICAL: Without tearDown(), browser windows pile up.
     * After 10 tests without tearDown: 10 Chrome windows open, RAM spikes.
     */
    @AfterMethod(alwaysRun = true)
    @Parameters({"platform"})
    public void tearDown(@Optional("web") String platformStr) {

        Platform platform = Platform.valueOf(
            platformStr.toUpperCase().replace("-", "_")
        );

        log.info("🛑 Tearing down: {}", platform);

        switch (platform) {
            case WEB:
                DriverFactory.quitWebDriver();
                break;
            case ANDROID:
            case IOS:
            case MOBILE_WEB:
                DriverFactory.quitMobileDriver();
                break;
        }

        log.info("═══════════════════════════════════════════");
    }


    // ══════════════════════════════════════════════════════════════
    //  CONVENIENCE GETTERS
    //  Subclass tests call getWebDriver() instead of importing DriverFactory
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns the WebDriver for the current thread.
     * Use in web test classes: new HomePage(getWebDriver())
     */
    protected WebDriver getWebDriver() {
        return DriverFactory.getWebDriver();
    }

    /**
     * Returns the AppiumDriver for the current thread.
     * Use in mobile test classes: new AndroidHomePage(getMobileDriver())
     */
    protected AppiumDriver getMobileDriver() {
        return DriverFactory.getMobileDriver();
    }
}
