package com.ecommerce.locators.mobile.android;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * AndroidHomeLocators — locators for the Android app Home Screen.
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  HOW TO FIND ANDROID LOCATORS                                    │
 * │                                                                  │
 * │  Method 1 — Appium Inspector (recommended):                      │
 * │    1. Start emulator: run your AVD in Android Studio             │
 * │    2. Start Appium: run "appium" in terminal                     │
 * │    3. Open Appium Inspector at https://inspector.appiumpro.com   │
 * │    4. Connect using your capabilities, then click elements        │
 * │                                                                  │
 * │  Method 2 — adb dump:                                            │
 * │    adb shell uiautomator dump /sdcard/dump.xml                   │
 * │    adb pull /sdcard/dump.xml .                                   │
 * │    Open dump.xml — look for resource-id and content-desc         │
 * └──────────────────────────────────────────────────────────────────┘
 *
 * ANDROID LOCATOR PRIORITY (best → worst):
 *   1. accessibilityId (content-desc)   → Most stable. Set by developers.
 *   2. resource-id                      → Good. Format: "com.pkg:id/element"
 *   3. UiAutomator query                → Powerful Android-specific API.
 *   4. XPath                            → Works but slow — avoid if possible.
 */
public class AndroidHomeLocators {

    // ── SEARCH ────────────────────────────────────────────────────────────────

    // accessibilityId = content-desc attribute in the Android XML layout
    // Developers set this via android:contentDescription="Search products"
    public static final By SEARCH_BAR = AppiumBy.accessibilityId("Search products");

    // resource-id: full format is "packageName:id/elementId"
    public static final By SEARCH_RESULTS =
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"com.restaurantware.app:id/searchResults\")"
        );

    // ── BOTTOM NAVIGATION BAR ─────────────────────────────────────────────────

    public static final By CART_BUTTON    = AppiumBy.accessibilityId("Cart");
    public static final By HOME_BUTTON    = AppiumBy.accessibilityId("Home");
    public static final By ACCOUNT_BUTTON = AppiumBy.accessibilityId("Account");
    public static final By SEARCH_BUTTON  = AppiumBy.accessibilityId("Search");

    // ── HOME SCREEN CONTENT ───────────────────────────────────────────────────

    // Featured products list (scrollable)
    public static final By FEATURED_LIST =
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"com.restaurantware.app:id/featuredProductsList\")"
        );

    // Hero banner / promotional image
    public static final By HERO_BANNER =
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"com.restaurantware.app:id/heroBanner\")"
        );

    // ── DYNAMIC LOCATOR BUILDERS ──────────────────────────────────────────────

    /**
     * Finds an element by its exact visible text.
     *
     * UiSelector().text() matches the EXACT displayed text.
     * For partial match: use UiSelector().textContains("partial text")
     *
     * Usage: By loc = AndroidHomeLocators.elementByText("Dinnerware");
     *        mobileActions.tap(loc);
     */
    public static By elementByText(String text) {
        return AppiumBy.androidUIAutomator(
            "new UiSelector().text(\"" + text + "\")"
        );
    }

    /**
     * Scrolls the screen until an element with the given text is visible,
     * then returns a locator for that element.
     *
     * WHY THIS IS BETTER THAN MANUAL SWIPES:
     *   This uses Android's native UiScrollable API.
     *   Faster, more reliable than simulated swipe gestures.
     *   Works even if the element is many screens away.
     *
     * Usage: driver.findElement(AndroidHomeLocators.scrollToText("Bowls"));
     */
    public static By scrollToText(String visibleText) {
        return AppiumBy.androidUIAutomator(
            "new UiScrollable(new UiSelector().scrollable(true))" +
            ".scrollIntoView(new UiSelector().text(\"" + visibleText + "\"))"
        );
    }

    /**
     * Finds element by its resource-id.
     * Use when you have the full resource-id string from Appium Inspector.
     *
     * @param resourceId  full resource-id e.g. "com.restaurantware.app:id/btnCheckout"
     */
    public static By byResourceId(String resourceId) {
        return AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"" + resourceId + "\")"
        );
    }
}
