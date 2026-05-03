package com.ecommerce.config;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import java.net.URL;
import java.time.Duration;

/**
 * DriverFactory creates and manages WebDriver and AppiumDriver instances.
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  WHY ThreadLocal?                                               │
 * │                                                                 │
 * │  When tests run in PARALLEL, each test runs in its own Thread.  │
 * │  ThreadLocal gives each thread its OWN private copy of the      │
 * │  driver — they never share or interfere with each other.        │
 * │                                                                 │
 * │  ANALOGY: A hotel with 3 guests. Each guest gets their OWN      │
 * │  room key (driver). They don't share one key (no conflicts).    │
 * └─────────────────────────────────────────────────────────────────┘
 *
 * IMPORTANT — always call quit() after tests:
 *   quitWebDriver() or quitMobileDriver() in @AfterMethod.
 *   Without quit(), browser processes pile up and eat memory.
 *   ThreadLocal.remove() prevents memory leaks inside the JVM.
 */
public class DriverFactory {

    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    // Each parallel thread gets its own WebDriver — no shared state!
    private static final ThreadLocal<WebDriver>    webDriver    = new ThreadLocal<>();
    private static final ThreadLocal<AppiumDriver> mobileDriver = new ThreadLocal<>();


    // ══════════════════════════════════════════════════════════════
    //  WEB DRIVER  (Chrome / Firefox / Edge)
    // ══════════════════════════════════════════════════════════════

    /**
     * Creates a WebDriver for the browser set in config.properties.
     *
     * WebDriverManager.setup() automatically:
     *   - Detects your installed browser version
     *   - Downloads the matching driver binary (chromedriver.exe etc.)
     *   - Sets the system property so Selenium finds it
     *   → You NEVER need to manually download drivers again!
     *
     * @return the started WebDriver instance
     */
    public static WebDriver initWebDriver() {
        String browser = ConfigReader.getBrowser().toLowerCase();
        WebDriver driver;

        log.info("🌐 Initializing browser: {}", browser);

        switch (browser) {

            case "chrome":
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOptions = new ChromeOptions();
                chromeOptions.addArguments("--disable-notifications"); // Block browser popups
                chromeOptions.addArguments("--start-maximized");        // Full screen
                chromeOptions.addArguments("--disable-infobars");       // Hide automation bar
                if (ConfigReader.isHeadless()) {
                    // Headless = no visible window. Faster for CI/CD pipelines.
                    chromeOptions.addArguments("--headless=new");
                    chromeOptions.addArguments("--window-size=1920,1080");
                    log.info("  → Running in Headless mode");
                }
                driver = new ChromeDriver(chromeOptions);
                break;

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                driver = new FirefoxDriver();
                break;

            case "edge":
                WebDriverManager.edgedriver().setup();
                driver = new EdgeDriver();
                break;

            default:
                throw new RuntimeException(
                    "❌ Unknown browser: '" + browser + "'. " +
                    "Valid values: chrome | firefox | edge"
                );
        }

        // Implicit wait: how long Selenium waits for an element before failing.
        // We use Explicit waits in WaitUtils for smart per-element control.
        driver.manage().timeouts()
              .implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));

        driver.manage().window().maximize();
        driver.get(ConfigReader.getURL());

        log.info("✅ Browser started. URL: {}", ConfigReader.getURL());

        // Store in ThreadLocal so this thread can retrieve its driver later
        webDriver.set(driver);
        return driver;
    }

    /**
     * Returns the WebDriver for the current thread.
     * Call this from page objects or tests: DriverFactory.getWebDriver()
     */
    public static WebDriver getWebDriver() {
        return webDriver.get();
    }

    /**
     * Quits the browser and cleans up ThreadLocal.
     * ALWAYS call this in @AfterMethod — even if the test fails.
     */
    public static void quitWebDriver() {
        WebDriver driver = webDriver.get();
        if (driver != null) {
            driver.quit();          // Close browser process
            webDriver.remove();     // Remove from ThreadLocal (prevent memory leak)
            log.info("🔴 Browser closed.");
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  MOBILE DRIVER  (Android / iOS / Mobile Web)
    // ══════════════════════════════════════════════════════════════

    /**
     * Creates an AppiumDriver for the given platform.
     *
     * PREREQUISITES BEFORE CALLING:
     *   Android: run "adb devices" — confirm device/emulator is listed
     *            run "appium" — Appium server must be running
     *   iOS:     open Xcode Simulator, then run "appium"
     *            WebDriverAgent must be built on the device
     *
     * @param platform  Platform.ANDROID | Platform.IOS | Platform.MOBILE_WEB
     * @return the started AppiumDriver instance
     */
    public static AppiumDriver initMobileDriver(Platform platform) {
        log.info("📱 Initializing mobile driver for platform: {}", platform);
        AppiumDriver driver;

        try {
            URL serverUrl = new URL(ConfigReader.getAppiumServerUrl());

            switch (platform) {
                case ANDROID:
                    driver = createAndroidDriver(serverUrl);
                    break;
                case IOS:
                    driver = createIOSDriver(serverUrl);
                    break;
                case MOBILE_WEB:
                    driver = createMobileWebDriver(serverUrl);
                    break;
                default:
                    throw new RuntimeException("Unsupported platform: " + platform);
            }

        } catch (Exception e) {
            throw new RuntimeException(
                "❌ Mobile driver init failed for " + platform + ": " + e.getMessage(), e
            );
        }

        // Same implicit wait as web for consistency
        driver.manage().timeouts()
              .implicitlyWait(Duration.ofSeconds(ConfigReader.getImplicitWait()));

        log.info("✅ Mobile driver started on {}", platform);
        mobileDriver.set(driver);
        return driver;
    }


    // ─── ANDROID ─────────────────────────────────────────────────────────────

    /**
     * Sets up Android capabilities using UiAutomator2Options.
     *
     * CAPABILITIES = settings that tell Appium:
     *   - Which device to use (deviceName)
     *   - Which app to open (appPackage + appActivity)
     *   - Which automation engine to use (UiAutomator2)
     *
     * noReset=true → don't reinstall the app before each test (faster runs).
     * Set noReset=false if you need a clean app state for each test.
     */
    private static AndroidDriver createAndroidDriver(URL serverUrl) {
        UiAutomator2Options options = new UiAutomator2Options();

        options.setPlatformName("Android");
        options.setPlatformVersion(ConfigReader.getAndroidPlatformVersion()); // e.g. "13.0"
        options.setDeviceName(ConfigReader.getAndroidDeviceName());           // e.g. "emulator-5554"
        options.setAppPackage(ConfigReader.getAndroidAppPackage());           // e.g. "com.rw.app"
        options.setAppActivity(ConfigReader.getAndroidAppActivity());         // e.g. "com.rw.app.MainActivity"
        options.setAutomationName(ConfigReader.getAndroidAutomationName());   // "UiAutomator2"
        options.setNoReset(true); // Keep app data between tests

        // To install a fresh APK instead of using the already-installed app:
        // options.setApp(ConfigReader.getAndroidAppPath());

        log.info("  → Android: package={}", ConfigReader.getAndroidAppPackage());
        return new AndroidDriver(serverUrl, options);
    }


    // ─── iOS ─────────────────────────────────────────────────────────────────

    /**
     * Sets up iOS capabilities using XCUITestOptions.
     *
     * KEY DIFFERENCE from Android:
     *   iOS uses bundleId (e.g. "com.restaurantware.app") instead of
     *   appPackage + appActivity. There is no concept of "Activity" in iOS.
     */
    private static IOSDriver createIOSDriver(URL serverUrl) {
        XCUITestOptions options = new XCUITestOptions();

        options.setPlatformName("iOS");
        options.setPlatformVersion(ConfigReader.getIOSPlatformVersion()); // e.g. "17.0"
        options.setDeviceName(ConfigReader.getIOSDeviceName());           // e.g. "iPhone 15"
        options.setBundleId(ConfigReader.getIOSBundleId());               // e.g. "com.rw.app"
        options.setAutomationName(ConfigReader.getIOSAutomationName());   // "XCUITest"
        options.setNoReset(true);

        log.info("  → iOS: bundleId={}", ConfigReader.getIOSBundleId());
        return new IOSDriver(serverUrl, options);
    }


    // ─── MOBILE WEB ──────────────────────────────────────────────────────────

    /**
     * Sets up Mobile Web capabilities.
     *
     * MOBILE WEB = opens a real browser (Chrome/Safari) on the device.
     *
     * KEY TRICK: set "browserName" capability instead of appPackage.
     *   → Appium opens the browser app automatically
     *   → Your Selenium locators (By.cssSelector, By.id) work as normal!
     *   → Same page objects as web tests can be REUSED here.
     *
     * For Android: uses Chrome browser on the device.
     * For iOS:     uses Safari (set options.setBrowserName("Safari") for iOS).
     */
    private static AndroidDriver createMobileWebDriver(URL serverUrl) {
        UiAutomator2Options options = new UiAutomator2Options();

        options.setPlatformName("Android");
        options.setPlatformVersion(ConfigReader.getMobileWebPlatformVersion());
        options.setDeviceName(ConfigReader.getMobileWebDeviceName());
        // browserName tells Appium to open the browser — NOT a native app
        options.setCapability("browserName", ConfigReader.getMobileWebBrowserName());
        options.setAutomationName("UiAutomator2");

        AndroidDriver driver = new AndroidDriver(serverUrl, options);
        // Navigate to the target URL in the mobile browser
        driver.get(ConfigReader.getMobileWebUrl());

        log.info("  → Mobile Web: browser={} url={}",
            ConfigReader.getMobileWebBrowserName(), ConfigReader.getMobileWebUrl());
        return driver;
    }


    // ─── MOBILE DRIVER ACCESSORS ─────────────────────────────────────────────

    /**
     * Returns the AppiumDriver for the current thread.
     */
    public static AppiumDriver getMobileDriver() {
        return mobileDriver.get();
    }

    /**
     * Quits the Appium session and cleans up ThreadLocal.
     */
    public static void quitMobileDriver() {
        AppiumDriver driver = mobileDriver.get();
        if (driver != null) {
            driver.quit();
            mobileDriver.remove();
            log.info("🔴 Mobile driver closed.");
        }
    }
}
