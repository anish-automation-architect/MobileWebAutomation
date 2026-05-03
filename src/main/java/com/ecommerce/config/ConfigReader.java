package com.ecommerce.config;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * ConfigReader loads all key=value pairs from config.properties.
 *
 * WHY THIS CLASS EXISTS:
 *   We never hardcode URLs, browser names, or device IDs in test code.
 *   If you switch environments (Production → Staging), you update ONE file.
 *   All test files stay unchanged.
 *
 * DESIGN PATTERN — SINGLETON via static block:
 *   The 'static { }' block runs exactly ONCE when this class is first used.
 *   All methods are static — call ConfigReader.getBrowser() from anywhere.
 *
 * FAIL FAST:
 *   If config.properties is missing or a key is not found,
 *   we throw a RuntimeException with a clear message immediately.
 *   This prevents confusing NullPointerExceptions deep inside tests.
 */
public class ConfigReader {

    private static final Logger log = LogManager.getLogger(ConfigReader.class);

    // Properties holds all key=value pairs loaded from the file
    private static Properties props;

    // Static block: runs ONCE the first time ConfigReader is referenced
    static {
        props = new Properties();
        try {
            FileInputStream file = new FileInputStream(
                "src/test/resources/config.properties"
            );
            props.load(file);
            log.info("✅ config.properties loaded successfully.");
        } catch (IOException e) {
            // Crash early with a clear message — don't silently fail
            throw new RuntimeException(
                "❌ config.properties not found! " +
                "Expected at: src/test/resources/config.properties", e
            );
        }
    }

    // ══════════════════════════════════════════════════════════
    // WEB GETTERS
    // ══════════════════════════════════════════════════════════

    /** Returns: chrome | firefox | edge */
    public static String getBrowser() { return get("browser"); }

    /** Returns: the website URL to open */
    public static String getURL() { return get("url"); }

    /** Returns: implicit wait timeout in seconds (as int) */
    public static int getImplicitWait() {
        return Integer.parseInt(get("implicitWait"));
    }

    /** Returns: max number of retries for flaky tests */
    public static int getMaxRetry() {
        return Integer.parseInt(get("maxRetry"));
    }

    /** Returns: true if headless Chrome is enabled */
    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless"));
    }

    // ══════════════════════════════════════════════════════════
    // APPIUM SERVER
    // ══════════════════════════════════════════════════════════

    /** Returns: Appium server URL e.g. http://127.0.0.1:4723 */
    public static String getAppiumServerUrl() { return get("appiumServerUrl"); }

    // ══════════════════════════════════════════════════════════
    // ANDROID GETTERS
    // ══════════════════════════════════════════════════════════

    public static String getAndroidPlatformVersion() { return get("android.platformVersion"); }
    public static String getAndroidDeviceName()      { return get("android.deviceName"); }
    public static String getAndroidAppPackage()      { return get("android.appPackage"); }
    public static String getAndroidAppActivity()     { return get("android.appActivity"); }
    public static String getAndroidAutomationName()  { return get("android.automationName"); }

    // ══════════════════════════════════════════════════════════
    // iOS GETTERS
    // ══════════════════════════════════════════════════════════

    public static String getIOSPlatformVersion() { return get("ios.platformVersion"); }
    public static String getIOSDeviceName()      { return get("ios.deviceName"); }
    public static String getIOSBundleId()        { return get("ios.bundleId"); }
    public static String getIOSAutomationName()  { return get("ios.automationName"); }

    // ══════════════════════════════════════════════════════════
    // MOBILE WEB GETTERS
    // ══════════════════════════════════════════════════════════

    public static String getMobileWebBrowserName()     { return get("mobileWeb.browserName"); }
    public static String getMobileWebDeviceName()      { return get("mobileWeb.deviceName"); }
    public static String getMobileWebPlatformVersion() { return get("mobileWeb.platformVersion"); }
    public static String getMobileWebUrl()             { return get("mobileWeb.url"); }

    // ══════════════════════════════════════════════════════════
    // PRIVATE HELPER
    // ══════════════════════════════════════════════════════════

    /**
     * Gets a property value by key.
     * Throws a clear RuntimeException if the key is missing or empty.
     * We NEVER return null silently — that causes confusing failures later.
     */
    private static String get(String key) {
        String value = props.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException(
                "❌ Property '" + key + "' not found in config.properties! " +
                "Please add it and re-run."
            );
        }
        return value.trim();
    }
}
