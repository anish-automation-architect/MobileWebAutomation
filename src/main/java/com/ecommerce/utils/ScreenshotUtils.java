package com.ecommerce.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * ScreenshotUtils — captures and saves screenshots on test failure.
 *
 * Screenshots are invaluable for debugging:
 *   "Why did the test fail at 2 AM on CI?"
 *   → Open the screenshot → see exactly what the page looked like.
 *
 * HOW SCREENSHOTS WORK:
 *   TakesScreenshot is implemented by all WebDriver/AppiumDriver classes.
 *   getScreenshotAs(OutputType.FILE) saves the screenshot as a temp PNG.
 *   We copy it to our screenshots/ folder with a meaningful name.
 *
 * INTEGRATION:
 *   Called from TestListeners.onTestFailure() automatically.
 *   Screenshot path is embedded in ExtentReport HTML.
 */
public class ScreenshotUtils {

    private static final Logger log = LogManager.getLogger(ScreenshotUtils.class);

    // All screenshots go into this folder (relative to project root)
    private static final String SCREENSHOT_DIR = "screenshots/";

    /**
     * Captures a screenshot of the current browser/app state.
     *
     * @param driver    The WebDriver (or AppiumDriver — both implement TakesScreenshot)
     * @param testName  Used as part of the filename (e.g., "HomePageTests_loginTest")
     * @return          Absolute path to the saved PNG file (for ExtentReport to embed)
     */
    public static String captureScreenshot(WebDriver driver, String testName) {
        try {
            // TakesScreenshot captures the current state as a PNG temp file
            File sourceFile = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.FILE);

            // Create screenshots directory if it doesn't exist yet
            Files.createDirectories(Paths.get(SCREENSHOT_DIR));

            // Include timestamp in filename so screenshots don't overwrite each other
            // Format: "2024-01-15_14-30-05"
            String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss"));

            // Final filename: "LoginTests_should_login_2024-01-15_14-30-05.png"
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = SCREENSHOT_DIR + fileName;

            // Copy temp file to our screenshots folder
            Files.copy(
                sourceFile.toPath(),
                Paths.get(filePath),
                StandardCopyOption.REPLACE_EXISTING
            );

            log.info("📸 Screenshot saved: {}", filePath);

            // Return absolute path — ExtentReport needs this to embed the image
            return new File(filePath).getAbsolutePath();

        } catch (IOException e) {
            log.error("❌ Failed to save screenshot for '{}': {}", testName, e.getMessage());
            return ""; // Return empty string — don't crash the listener on screenshot failure
        }
    }
}
