package com.ecommerce.utils;

import com.ecommerce.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * RetryAnalyzer — automatically retries failed tests.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  WHY RETRY?                                                    │
 * │                                                                │
 * │  Some tests fail due to TEMPORARY issues, not real bugs:       │
 * │    - Network lag (element loaded 200ms too late)               │
 * │    - CI/CD machine under load (slower than dev machine)        │
 * │    - Browser startup glitch                                    │
 * │    - Appium server momentary hiccup                            │
 * │                                                                │
 * │  Retry gives the test a second chance.                         │
 * │  If it passes on retry → it was a flaky environment issue.     │
 * │  If it fails all retries → it's a real bug, mark as FAILED.   │
 * │                                                                │
 * │  ⚠️ IMPORTANT: retries should supplement (not replace)         │
 * │  fixing root causes. Watch which tests retry frequently and    │
 * │  investigate the underlying timing issue.                      │
 * └────────────────────────────────────────────────────────────────┘
 *
 * HOW TO USE:
 *   Option A — Per test (explicit):
 *     @Test(retryAnalyzer = RetryAnalyzer.class)
 *
 *   Option B — Globally in TestListeners (apply to all tests):
 *     In onTestFailure(), check if retryAnalyzer is set and set it.
 *
 * maxRetry is read from config.properties: maxRetry=1
 * Change it in config without touching code.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

    private static final Logger log = LogManager.getLogger(RetryAnalyzer.class);

    // Track how many times THIS specific test has been retried
    private int retryCount = 0;

    // Read max retries from config — 0 means no retries
    private final int MAX_RETRY_COUNT = ConfigReader.getMaxRetry();

    /**
     * TestNG calls this method automatically after EVERY test failure.
     *
     * @param result  The result object for the failed test
     *                (contains test name, class, throwable, etc.)
     *
     * @return true  = retry the test (TestNG will run it again)
     *         false = don't retry (TestNG marks it as FAILED)
     */
    @Override
    public boolean retry(ITestResult result) {
        if (retryCount < MAX_RETRY_COUNT) {
            retryCount++;

            log.warn("🔄 RETRYING '{}' — attempt {} of {} | Cause: {}",
                result.getName(),
                retryCount,
                MAX_RETRY_COUNT,
                result.getThrowable() != null
                    ? result.getThrowable().getMessage()
                    : "Unknown"
            );

            return true; // Retry!

        } else {
            log.error("❌ '{}' FAILED after {} retry attempt(s). Marking as FAILED.",
                result.getName(), MAX_RETRY_COUNT);
            return false; // No more retries
        }
    }
}
