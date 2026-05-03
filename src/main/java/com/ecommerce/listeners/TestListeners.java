package com.ecommerce.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.ecommerce.config.DriverFactory;
import com.ecommerce.reports.ExtentReportManager;
import com.ecommerce.utils.ScreenshotUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.*;

/**
 * TestListeners hooks into TestNG's test lifecycle events.
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  TESTNG LISTENER EVENTS (in order of execution)                  │
 * │                                                                  │
 * │  ISuiteListener:                                                 │
 * │    onStart(suite)   → suite begins   → init ExtentReports        │
 * │    onFinish(suite)  → suite ends     → flush (save) report       │
 * │                                                                  │
 * │  ITestListener:                                                  │
 * │    onTestStart()    → @Test begins   → create report entry       │
 * │    onTestSuccess()  → @Test passes   → log PASS                  │
 * │    onTestFailure()  → @Test fails    → log FAIL + screenshot     │
 * │    onTestSkipped()  → @Test skipped  → log SKIP                  │
 * └──────────────────────────────────────────────────────────────────┘
 *
 * PARALLEL SAFETY — ThreadLocal<ExtentTest>:
 *   When 3 tests run in parallel, each has its own thread.
 *   ThreadLocal ensures each thread writes to ITS OWN ExtentTest entry.
 *   Without ThreadLocal, 3 tests would write to the SAME entry — chaos!
 *
 * REGISTRATION in testng.xml:
 *   <listeners>
 *     <listener class-name="com.ecommerce.listeners.TestListeners"/>
 *   </listeners>
 *   Registered ONCE at suite level → applies to ALL tests automatically.
 */
public class TestListeners implements ITestListener, ISuiteListener {

    private static final Logger log = LogManager.getLogger(TestListeners.class);

    // Shared across all tests in the suite
    private static ExtentReports extentReports;

    // Each parallel thread gets its OWN ExtentTest log entry
    private static final ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();


    // ══════════════════════════════════════════════════════════════
    //  SUITE LIFECYCLE
    // ══════════════════════════════════════════════════════════════

    /**
     * Called ONCE when the entire test suite starts.
     * Perfect place to initialize resources shared across all tests.
     */
    @Override
    public void onStart(ISuite suite) {
        log.info("╔══════════════════════════════════════════╗");
        log.info("║  TEST SUITE STARTED: {}  ║", suite.getName());
        log.info("╚══════════════════════════════════════════╝");

        // Initialize report — all tests will add entries to this instance
        extentReports = ExtentReportManager.getInstance();
    }

    /**
     * Called ONCE when the entire test suite finishes.
     * flush() writes all collected results to the HTML file.
     *
     * ⚠️ Without flush(), the HTML report file is EMPTY!
     */
    @Override
    public void onFinish(ISuite suite) {
        log.info("╔══════════════════════════════════════════╗");
        log.info("║  TEST SUITE FINISHED: {}  ║", suite.getName());
        log.info("╚══════════════════════════════════════════╝");

        if (extentReports != null) {
            extentReports.flush(); // Write everything to HTML file
            log.info("📊 ExtentReport saved successfully.");
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  TEST LIFECYCLE
    // ══════════════════════════════════════════════════════════════

    /**
     * Called BEFORE each @Test method starts.
     * Creates a new test entry in ExtentReport for this specific test.
     *
     * ITestResult.getMethod().getMethodName() = the @Test method name
     * ITestResult.getMethod().getDescription() = @Test(description = "...")
     */
    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String testDesc = result.getMethod().getDescription();

        log.info("▶️ TEST STARTED: {}", testName);

        // Create a new entry in the report for this test
        ExtentTest test = extentReports.createTest(testName, testDesc);
        test.log(Status.INFO, "Test started on: " + result.getTestClass().getName());

        // Store in ThreadLocal so onTestSuccess/Failure for THIS thread can access it
        extentTest.set(test);
    }

    /**
     * Called when @Test passes.
     */
    @Override
    public void onTestSuccess(ITestResult result) {
        log.info("✅ TEST PASSED: {}", result.getMethod().getMethodName());
        extentTest.get().log(Status.PASS, "✅ Test Passed!");
    }

    /**
     * Called when @Test throws an exception (failure).
     * Logs the failure reason AND captures a screenshot.
     */
    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        log.error("❌ TEST FAILED: {}", testName);

        // Log the failure reason (exception message)
        Throwable cause = result.getThrowable();
        extentTest.get().log(Status.FAIL,
            "❌ Failed: " + (cause != null ? cause.getMessage() : "Unknown cause")
        );

        // Capture screenshot and embed in report
        try {
            // Try web driver first, fall back to mobile driver
            WebDriver driver = DriverFactory.getWebDriver();
            if (driver == null) {
                driver = DriverFactory.getMobileDriver();
            }

            if (driver != null) {
                String screenshotPath = ScreenshotUtils.captureScreenshot(driver, testName);
                if (!screenshotPath.isEmpty()) {
                    // addScreenCaptureFromPath embeds the image in the HTML report
                    extentTest.get().addScreenCaptureFromPath(
                        screenshotPath, "📸 Failure Screenshot"
                    );
                }
            } else {
                extentTest.get().log(Status.WARNING, "No driver available for screenshot.");
            }

        } catch (Exception e) {
            log.warn("Could not capture screenshot: {}", e.getMessage());
            extentTest.get().log(Status.WARNING, "Screenshot capture failed: " + e.getMessage());
        }
    }

    /**
     * Called when @Test is skipped (dependency failed, or @Test(enabled=false)).
     */
    @Override
    public void onTestSkipped(ITestResult result) {
        log.warn("⏭️ TEST SKIPPED: {}", result.getMethod().getMethodName());
        extentTest.get().log(Status.SKIP,
            "⏭️ Test skipped: " +
            (result.getThrowable() != null ? result.getThrowable().getMessage() : "no reason given")
        );
    }
}
