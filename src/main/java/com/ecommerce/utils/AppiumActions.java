package com.ecommerce.utils;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;

import java.time.Duration;
import java.util.Arrays;

/**
 * AppiumActions — mobile-specific gestures and interactions.
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  APPIUM 2.x GESTURE API — W3C Actions API                        │
 * │                                                                  │
 * │  Old (deprecated): TouchAction, MultiTouchAction                 │
 * │  New (correct):    W3C PointerInput + Sequence                   │
 * │                                                                  │
 * │  NEVER use TouchAction in new code — it was removed in           │
 * │  Appium 2.x and java-client 8.x.                                 │
 * │                                                                  │
 * │  HOW W3C ACTIONS WORK:                                           │
 * │  1. PointerInput = represents a pointing device (finger/mouse)   │
 * │  2. Sequence = ordered list of actions for that pointer          │
 * │  3. addAction() = append each step (move, press, release)        │
 * │  4. driver.perform() = execute the full sequence                 │
 * └──────────────────────────────────────────────────────────────────┘
 */
public class AppiumActions {

    private static final Logger log = LogManager.getLogger(AppiumActions.class);

    private final AppiumDriver driver;
    private final WaitUtils waitUtils;

    public AppiumActions(AppiumDriver driver) {
        this.driver    = driver;
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  BASIC INTERACTIONS (work on Android, iOS, and Mobile Web)
    // ══════════════════════════════════════════════════════════════

    /** Tap an element (mobile equivalent of click) */
    public void tap(By locator) {
        log.debug("👆 Tapping: {}", locator);
        waitUtils.waitForClickable(locator).click();
    }

    /** Type text into a mobile input field (clears first) */
    public void enterText(By locator, String text) {
        log.debug("⌨️ Entering '{}' into: {}", text, locator);
        WebElement el = waitUtils.waitForVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    /** Get text from a mobile element */
    public String getText(By locator) {
        return waitUtils.waitForVisible(locator).getText().trim();
    }

    /**
     * Check if element is visible on the current screen.
     * Returns false (not throws) if element is not found.
     */
    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false;
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  CORE SWIPE (W3C Actions API — works on Android + iOS)
    // ══════════════════════════════════════════════════════════════

    /**
     * Performs a swipe gesture by simulating a finger touch and drag.
     *
     * HOW IT WORKS STEP BY STEP:
     *   Step 1: createPointerMove(0ms) → Move finger to start position
     *           (Duration.ZERO = instant move, not a drag yet)
     *
     *   Step 2: createPointerDown  → Press down (finger makes contact)
     *
     *   Step 3: createPointerMove(durationMs) → Drag finger to end position
     *           (the duration controls speed: fast=100ms, slow=1000ms)
     *
     *   Step 4: createPointerUp   → Lift finger (release touch)
     *
     * @param startX      X coordinate where finger touches (pixels from left)
     * @param startY      Y coordinate where finger touches (pixels from top)
     * @param endX        X coordinate where finger lifts
     * @param endY        Y coordinate where finger lifts
     * @param durationMs  How long the drag takes (slower = more realistic)
     */
    public void swipe(int startX, int startY, int endX, int endY, int durationMs) {
        // PointerInput.Kind.TOUCH = a finger (vs MOUSE for desktop)
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        Sequence swipeSequence = new Sequence(finger, 1)
            // Move finger to starting position (instant)
            .addAction(finger.createPointerMove(
                Duration.ZERO, PointerInput.Origin.viewport(), startX, startY
            ))
            // Press down — finger touches the screen
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            // Drag to end position over the specified duration
            .addAction(finger.createPointerMove(
                Duration.ofMillis(durationMs), PointerInput.Origin.viewport(), endX, endY
            ))
            // Lift finger — end of gesture
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        // Execute the gesture on the device
        driver.perform(Arrays.asList(swipeSequence));
        log.debug("↔️ Swipe: ({},{}) → ({},{}) in {}ms", startX, startY, endX, endY, durationMs);
    }


    // ══════════════════════════════════════════════════════════════
    //  DIRECTIONAL SWIPES — convenience methods
    // ══════════════════════════════════════════════════════════════

    /**
     * Swipe upward (reveals content BELOW — scroll down).
     *
     * ANALOGY: Like pulling a page up with your finger.
     * Start at 75% of screen height, end at 25%.
     */
    public void swipeUp() {
        Dimension size = driver.manage().window().getSize();
        int centerX = size.width  / 2;
        int startY  = (int)(size.height * 0.75); // Lower part of screen
        int endY    = (int)(size.height * 0.25); // Upper part of screen
        swipe(centerX, startY, centerX, endY, 700);
        log.info("⬆️ Swiped up");
    }

    /**
     * Swipe downward (reveals content ABOVE — scroll up / pull-to-refresh).
     */
    public void swipeDown() {
        Dimension size = driver.manage().window().getSize();
        int centerX = size.width  / 2;
        int startY  = (int)(size.height * 0.25); // Upper part
        int endY    = (int)(size.height * 0.75); // Lower part
        swipe(centerX, startY, centerX, endY, 700);
        log.info("⬇️ Swiped down");
    }

    /**
     * Swipe left (go to NEXT item in a horizontal carousel/viewpager).
     */
    public void swipeLeft() {
        Dimension size = driver.manage().window().getSize();
        int startX = (int)(size.width * 0.80); // Right side
        int endX   = (int)(size.width * 0.20); // Left side
        int centerY = size.height / 2;
        swipe(startX, centerY, endX, centerY, 600);
        log.info("⬅️ Swiped left");
    }

    /**
     * Swipe right (go to PREVIOUS item in a carousel).
     */
    public void swipeRight() {
        Dimension size = driver.manage().window().getSize();
        int startX = (int)(size.width * 0.20); // Left side
        int endX   = (int)(size.width * 0.80); // Right side
        int centerY = size.height / 2;
        swipe(startX, centerY, endX, centerY, 600);
        log.info("➡️ Swiped right");
    }


    // ══════════════════════════════════════════════════════════════
    //  SCROLL TO ELEMENT
    // ══════════════════════════════════════════════════════════════

    /**
     * Generic: swipe up until element becomes visible (max N tries).
     * Works on both Android and iOS.
     *
     * WHEN TO USE: Long scrollable lists where element is off-screen.
     *
     * For Android: prefer androidScrollToText() — it uses the native
     * UiScrollable API which is faster and more reliable.
     *
     * @param locator    The element to scroll to
     * @param maxSwipes  Give up after this many swipes
     * @return           The visible WebElement
     */
    public WebElement scrollUntilVisible(By locator, int maxSwipes) {
        log.info("🔍 Scrolling to find element (max {} swipes): {}", maxSwipes, locator);

        for (int i = 0; i < maxSwipes; i++) {
            try {
                WebElement el = driver.findElement(locator);
                if (el.isDisplayed()) {
                    log.info("✅ Element found after {} swipe(s)", i);
                    return el;
                }
            } catch (NoSuchElementException ignored) {
                // Not visible yet — keep swiping
            }
            swipeUp();
        }

        throw new RuntimeException(
            "❌ Element not found after " + maxSwipes + " swipes: " + locator
        );
    }

    /**
     * ANDROID ONLY — Uses the native UiScrollable API.
     *
     * WHY FASTER THAN SWIPE?
     *   Swipe simulation: Appium sends touch events one step at a time.
     *   UiScrollable: Android OS handles the scroll natively — instant!
     *
     * UiScrollable query breakdown:
     *   new UiScrollable(...)          → finds the scrollable container
     *   .scrollIntoView(...)           → tells Android to scroll until visible
     *   new UiSelector().text("Bowls") → finds element by its exact text
     *
     * @param visibleText  Exact text shown on the element to scroll to
     * @return             The found WebElement
     */
    public WebElement androidScrollToText(String visibleText) {
        log.info("📜 Android native scroll to text: '{}'", visibleText);
        return driver.findElement(io.appium.java_client.AppiumBy.androidUIAutomator(
            "new UiScrollable(new UiSelector().scrollable(true))" +
            ".scrollIntoView(new UiSelector().text(\"" + visibleText + "\"))"
        ));
    }


    // ══════════════════════════════════════════════════════════════
    //  LONG PRESS
    // ══════════════════════════════════════════════════════════════

    /**
     * Long press (hold) on an element for a specified duration.
     *
     * USE FOR:
     *   - Opening context menus (long-press on item to see "Delete", "Share")
     *   - Starting drag-and-drop
     *   - Force touch / peek and pop on iOS
     *
     * How it works: same as swipe but with a long pause between
     * pointerDown and pointerUp (no movement).
     *
     * @param locator  Element to long-press
     * @param holdMs   How long to hold in milliseconds (e.g., 1500 = 1.5s)
     */
    public void longPress(By locator, int holdMs) {
        log.info("👇 Long pressing for {}ms: {}", holdMs, locator);

        WebElement el = waitUtils.waitForVisible(locator);

        // Calculate the center of the element to press
        Point    location = el.getLocation();
        Dimension size    = el.getSize();
        int centerX = location.x + size.width  / 2;
        int centerY = location.y + size.height / 2;

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");

        Sequence longPressSequence = new Sequence(finger, 1)
            // Move to element center
            .addAction(finger.createPointerMove(
                Duration.ZERO, PointerInput.Origin.viewport(), centerX, centerY
            ))
            // Press down
            .addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()))
            // HOLD in place for holdMs (this is what makes it a "long press")
            .addAction(finger.createPointerMove(
                Duration.ofMillis(holdMs), PointerInput.Origin.viewport(), centerX, centerY
            ))
            // Release
            .addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(Arrays.asList(longPressSequence));
        log.info("✅ Long press complete.");
    }


    // ══════════════════════════════════════════════════════════════
    //  KEYBOARD
    // ══════════════════════════════════════════════════════════════

    /**
     * Hides the on-screen keyboard if it's currently showing.
     * Wraps in try-catch because hideKeyboard() throws if keyboard isn't open.
     */
    // ✅ AFTER — cast to platform-specific driver first
    public void hideKeyboard() {
        try {
            if (driver instanceof AndroidDriver) {
                ((AndroidDriver) driver).hideKeyboard();
            } else if (driver instanceof IOSDriver) {
                ((IOSDriver) driver).hideKeyboard();
            }
            log.debug("⌨️ Keyboard hidden.");
        } catch (Exception e) {
            // Keyboard was not showing — not an error, safe to ignore
            log.debug("Keyboard not visible or could not hide: {}", e.getMessage());
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  APP MANAGEMENT
    // ══════════════════════════════════════════════════════════════

    /**
     * Sends the app to the background (simulates pressing Home button).
     * After the duration, Appium brings the app back to the foreground.
     *
     * USE FOR: Testing app state after backgrounding (session persistence,
     * push notifications, etc.)
     *
     * @param seconds  How long to keep app in background
     */
    public void backgroundApp(int seconds) {
        log.info("📱 Backgrounding app for {}s...", seconds);
        if (driver instanceof AndroidDriver) {
            ((AndroidDriver) driver).runAppInBackground(Duration.ofSeconds(seconds));
        } else if (driver instanceof IOSDriver) {
            ((IOSDriver) driver).runAppInBackground(Duration.ofSeconds(seconds));
        }
        log.info("📱 App returned to foreground.");
    }

    /**
     * Tap at specific screen coordinates (x, y from top-left).
     * Use ONLY when element-based locators don't work.
     * Coordinates break on different screen sizes — avoid when possible.
     *
     * @param x  Pixels from left edge
     * @param y  Pixels from top edge
     */
    public void tapByCoordinates(int x, int y) {
        log.info("👆 Tapping coordinates: ({}, {})", x, y);
        swipe(x, y, x, y, 100); // Swipe of 0 distance = tap
    }
}
