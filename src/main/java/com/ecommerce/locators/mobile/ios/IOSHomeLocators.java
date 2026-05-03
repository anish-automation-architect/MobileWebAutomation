package com.ecommerce.locators.mobile.ios;

import io.appium.java_client.AppiumBy;
import org.openqa.selenium.By;

/**
 * IOSHomeLocators — locators for the iOS app Home Screen.
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │  HOW TO FIND iOS LOCATORS                                        │
 * │                                                                  │
 * │  Method 1 — Appium Inspector:                                    │
 * │    1. Build & run app in Xcode Simulator                         │
 * │    2. Start Appium: "appium" in terminal                         │
 * │    3. Open Appium Inspector, connect with iOS capabilities        │
 * │    4. Click elements to see their attributes                      │
 * │                                                                  │
 * │  Method 2 — Xcode Accessibility Inspector:                       │
 * │    Xcode → Open Developer Tool → Accessibility Inspector         │
 * │    Point at simulator — shows accessibilityLabel, identifier      │
 * └──────────────────────────────────────────────────────────────────┘
 *
 * iOS LOCATOR PRIORITY (best → worst):
 *   1. accessibilityId        → Set via accessibilityIdentifier in Swift
 *   2. iOSNsPredicateString   → Like CSS — powerful and readable
 *   3. iOSClassChain          → Hierarchical — faster than XPath
 *   4. XPath                  → Works but slow — avoid
 *
 * KEY DIFFERENCE FROM ANDROID:
 *   iOS has NO resource-id or content-desc.
 *   Use accessibilityIdentifier (set by devs in Swift/ObjC code).
 */
public class IOSHomeLocators {

    // ── SEARCH ────────────────────────────────────────────────────────────────

    // accessibilityId = accessibilityIdentifier set by developer in Swift:
    //   searchBar.accessibilityIdentifier = "searchBar"
    public static final By SEARCH_BAR =
        AppiumBy.accessibilityId("searchBar");

    // NSPredicate: like CSS for iOS. Finds ALL search fields on screen.
    // type = XCUIElement type (like HTML tag name in web)
    public static final By SEARCH_FIELD =
        AppiumBy.iOSNsPredicateString("type == 'XCUIElementTypeSearchField'");

    // ── BOTTOM TAB BAR ────────────────────────────────────────────────────────

    public static final By HOME_TAB    = AppiumBy.accessibilityId("Home Tab");
    public static final By CART_TAB    = AppiumBy.accessibilityId("Cart Tab");
    public static final By ACCOUNT_TAB = AppiumBy.accessibilityId("Account Tab");
    public static final By SEARCH_TAB  = AppiumBy.accessibilityId("Search Tab");

    // ── CONTENT ───────────────────────────────────────────────────────────────

    // iOSClassChain: faster than XPath, uses class hierarchy
    // XCUIElementTypeCollectionView = scrollable list in iOS
    // XCUIElementTypeCell[1] = first cell (1-indexed in iOS)
    public static final By FIRST_CATEGORY_CELL =
        AppiumBy.iOSClassChain(
            "**/XCUIElementTypeCollectionView/XCUIElementTypeCell[1]"
        );

    // Featured products scroll view
    public static final By FEATURED_SCROLL_VIEW =
        AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeScrollView' AND name == 'featuredProducts'"
        );

    // ── DYNAMIC LOCATOR BUILDERS ──────────────────────────────────────────────

    /**
     * Finds a button by its accessibility label.
     *
     * NSPredicate combines multiple conditions with AND/OR.
     * label = the text visible on the button.
     *
     * Usage: By loc = IOSHomeLocators.buttonWithLabel("Shop Now");
     */
    public static By buttonWithLabel(String label) {
        return AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeButton' AND label == '" + label + "'"
        );
    }

    /**
     * Finds a static text element (label) by its exact value.
     * Static text = UILabel in Swift (read-only text on screen).
     *
     * Usage: By loc = IOSHomeLocators.staticTextWithValue("Welcome back!");
     */
    public static By staticTextWithValue(String value) {
        return AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeStaticText' AND value == '" + value + "'"
        );
    }

    /**
     * Finds a cell containing specific text (for lists/tables).
     *
     * iOSClassChain: `**` means "anywhere in the hierarchy".
     * `XCUIElementTypeCell[\`label CONTAINS 'text'\`]` = cell where any
     * child element's label contains the search text.
     *
     * Usage: By loc = IOSHomeLocators.cellContaining("Dinnerware");
     */
    public static By cellContaining(String text) {
        return AppiumBy.iOSClassChain(
            "**/XCUIElementTypeCell[`label CONTAINS '" + text + "'`]"
        );
    }
}
