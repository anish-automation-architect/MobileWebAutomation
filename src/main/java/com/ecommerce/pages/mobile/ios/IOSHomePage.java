package com.ecommerce.pages.mobile.ios;

import com.ecommerce.locators.mobile.ios.IOSHomeLocators;
import com.ecommerce.utils.AppiumActions;
import com.ecommerce.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * IOSHomePage — Page Object for the iOS app's Home Screen.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  KEY iOS vs ANDROID DIFFERENCES IN THIS PAGE                  │
 * │                                                               │
 * │  Locators:  AppiumBy.iOSNsPredicateString / accessibilityId   │
 * │             (instead of Android resourceId / UiSelector)      │
 * │                                                               │
 * │  Search:    tap searchBar → type → send RETURN key            │
 * │             (iOS uses RETURN not ENTER)                       │
 * │                                                               │
 * │  Scroll:    mobileActions.scrollUntilVisible() or             │
 * │             iOSClassChain-based scrolling                     │
 * │             (no UiScrollable on iOS — Android-only)           │
 * │                                                               │
 * │  Gestures:  Same W3C swipe API works on iOS too               │
 * └────────────────────────────────────────────────────────────────┘
 *
 * Returned by: (starting page — created directly in test setUp)
 * Navigates to: IOSSearchResultPage, IOSCartPage
 */
public class IOSHomePage {

    private static final Logger log = LogManager.getLogger(IOSHomePage.class);

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;
    private final WaitUtils     waitUtils;

    public IOSHomePage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
        this.waitUtils     = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Searches for a product on the iOS app.
     *
     * iOS SEARCH FLOW:
     *   1. Tap SEARCH_BAR — activates the search UI (might show a keyboard)
     *   2. Type in SEARCH_FIELD — the actual text input element
     *   3. Send Keys.RETURN — iOS uses Return not Enter to submit
     *
     * WHY TAP THEN TYPE ON A DIFFERENT LOCATOR?
     *   On iOS, tapping the search bar often reveals an inner text field.
     *   SEARCH_BAR = the container you tap. SEARCH_FIELD = input inside.
     *
     * @param query  Text to search for
     * @return IOSSearchResultPage
     */
    public IOSSearchResultPage searchFor(String query) {
        log.info("🔍 iOS: searching for '{}'", query);

        // Step 1: Tap the search bar container to activate it
        mobileActions.tap(IOSHomeLocators.SEARCH_BAR);

        // Step 2: Type into the active search field
        mobileActions.enterText(IOSHomeLocators.SEARCH_FIELD, query);

        // Step 3: iOS uses RETURN key to submit (different from Android's ENTER)
        driver.findElement(IOSHomeLocators.SEARCH_FIELD)
              .sendKeys(org.openqa.selenium.Keys.RETURN);

        log.info("✅ Search submitted on iOS.");
        return new IOSSearchResultPage(driver);
    }

    /**
     * Taps the Cart tab in the iOS tab bar.
     *
     * iOS apps typically have a UITabBar at the bottom.
     * Tabs are identified by their accessibility identifier.
     *
     * @return IOSCartPage
     */
    public IOSCartPage goToCart() {
        log.info("🛒 iOS: navigating to cart tab...");
        mobileActions.tap(IOSHomeLocators.CART_TAB);
        return new IOSCartPage(driver);
    }

    /**
     * Taps the Account tab to go to user profile/account.
     *
     * @return IOSAccountPage
     */
    public IOSAccountPage goToAccount() {
        log.info("👤 iOS: navigating to account tab...");
        mobileActions.tap(IOSHomeLocators.ACCOUNT_TAB);
        return new IOSAccountPage(driver);
    }

    /**
     * Taps a button by its accessibility label.
     * Useful for hero banner CTAs like "Shop Now", "View Sale".
     *
     * @param label  Exact label text of the button
     */
    public void tapButton(String label) {
        log.info("👆 iOS: tapping button '{}'", label);
        mobileActions.tap(IOSHomeLocators.buttonWithLabel(label));
    }

    /**
     * Taps a category cell that contains the given text.
     * Scrolls until visible if off-screen.
     *
     * @param categoryName  Category text (e.g., "Tableware")
     */
    public void tapCategory(String categoryName) {
        log.info("📱 iOS: tapping category '{}'", categoryName);
        // Scroll until the category cell is visible (max 5 swipes)
        mobileActions.scrollUntilVisible(
            IOSHomeLocators.cellContaining(categoryName), 5
        ).click();
    }

    /**
     * Swipes the featured products carousel left (next item).
     *
     * @return this  For chaining
     */
    public IOSHomePage swipeCarouselLeft() {
        log.info("⬅️ iOS: swiping carousel left");
        mobileActions.swipeLeft();
        return this;
    }

    /**
     * Pull-to-refresh: swipes down on the home feed to refresh.
     * Common iOS pattern to reload content.
     *
     * @return this
     */
    public IOSHomePage pullToRefresh() {
        log.info("🔄 iOS: pulling to refresh...");
        mobileActions.swipeDown();
        return this;
    }

    /**
     * Sends the app to background then returns it.
     * Used to verify session persistence on iOS.
     *
     * @param seconds  How long to background the app
     * @return this
     */
    public IOSHomePage backgroundAndReturn(int seconds) {
        log.info("📱 iOS: backgrounding app for {}s...", seconds);
        mobileActions.backgroundApp(seconds);
        return this;
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /**
     * @return true if the home screen has loaded.
     * Checks that the search bar is visible — reliable indicator.
     */
    public boolean isLoaded() {
        return mobileActions.isDisplayed(IOSHomeLocators.SEARCH_BAR);
    }

    /**
     * @return true if a category with the given name is currently visible
     * (in the viewport — does NOT scroll to find it)
     */
    public boolean isCategoryVisible(String categoryName) {
        return mobileActions.isDisplayed(IOSHomeLocators.cellContaining(categoryName));
    }

    /**
     * @return true if the Cart tab is visible in the tab bar
     */
    public boolean isCartTabVisible() {
        return mobileActions.isDisplayed(IOSHomeLocators.CART_TAB);
    }
}
