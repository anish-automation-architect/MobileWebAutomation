package com.ecommerce.pages.mobile.android;

import com.ecommerce.locators.mobile.android.AndroidHomeLocators;
import com.ecommerce.utils.AppiumActions;
import com.ecommerce.utils.WaitUtils;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * AndroidHomePage — Page Object for the Android app's Home Screen.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  SAME POM RULES AS WEB — just different driver + locators     │
 * │                                                               │
 * │  Web:     SeleniumActions  + HomePageLocators (By.cssSelector) │
 * │  Android: AppiumActions    + AndroidHomeLocators (AppiumBy)   │
 * │                                                               │
 * │  The test structure is IDENTICAL — only the underneath        │
 * │  implementation differs. This is the power of POM.           │
 * └────────────────────────────────────────────────────────────────┘
 *
 * Returned by: (starting page — created directly in test setUp)
 * Navigates to: AndroidSearchResultPage, AndroidCartPage
 */
public class AndroidHomePage {

    private static final Logger log = LogManager.getLogger(AndroidHomePage.class);

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;
    private final WaitUtils     waitUtils;

    public AndroidHomePage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
        this.waitUtils     = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Searches for a product in the Android app.
     *
     * FLOW:
     *   1. Tap the search bar → keyboard appears
     *   2. Enter query text
     *   3. Hide keyboard (clean state)
     *   4. Submit via Enter key (or app may auto-search)
     *
     * @param query  Text to search for (e.g., "dinner plates")
     * @return       AndroidSearchResultPage
     */
    public AndroidSearchResultPage searchFor(String query) {
        log.info("🔍 Android: searching for '{}'", query);

        // Tap search bar to bring up keyboard and focus input
        mobileActions.tap(AndroidHomeLocators.SEARCH_BAR);

        // Type the search query
        mobileActions.enterText(AndroidHomeLocators.SEARCH_BAR, query);

        // Submit search — pressing Enter key on the mobile keyboard
        driver.findElement(AndroidHomeLocators.SEARCH_BAR)
              .sendKeys(org.openqa.selenium.Keys.ENTER);

        // Hide the on-screen keyboard after submitting
        mobileActions.hideKeyboard();

        log.info("✅ Search submitted on Android.");
        return new AndroidSearchResultPage(driver);
    }

    /**
     * Taps a category by its visible text.
     *
     * Uses Android's native UiScrollable to scroll and find by text.
     * This is MORE RELIABLE than simulating swipes because:
     *   - Works regardless of how far the element is scrolled off-screen
     *   - Uses Android OS's own scrolling algorithm
     *   - Much faster than repeated swipe-and-check cycles
     *
     * @param categoryName  Exact text displayed on the category (e.g., "Dinnerware")
     */
    public void tapCategory(String categoryName) {
        log.info("📱 Android: tapping category '{}'", categoryName);

        // androidScrollToText scrolls the list AND returns the element
        WebElement category = mobileActions.androidScrollToText(categoryName);
        category.click();
    }

    /**
     * Navigates to Cart via the bottom tab bar.
     *
     * @return AndroidCartPage
     */
    public AndroidCartPage goToCart() {
        log.info("🛒 Android: navigating to cart...");
        mobileActions.tap(AndroidHomeLocators.CART_BUTTON);
        return new AndroidCartPage(driver);
    }

    /**
     * Swipes the featured products carousel to the left (next item).
     *
     * Returns 'this' for chaining:
     *   home.swipeCarousel().swipeCarousel().swipeCarousel()
     *
     * @return this
     */
    public AndroidHomePage swipeCarousel() {
        log.info("⬅️ Android: swiping carousel left");
        mobileActions.swipeLeft();
        return this;
    }

    /**
     * Swipes UP to load more content (scroll down the home feed).
     *
     * @return this
     */
    public AndroidHomePage loadMoreContent() {
        mobileActions.swipeUp();
        return this;
    }

    /**
     * Long-press on a product card to see context menu (e.g., Quick Add to Cart).
     *
     * @param productLocator  Locator of the product card
     */
    public void longPressProduct(By productLocator) {
        log.info("👇 Android: long pressing product...");
        mobileActions.longPress(productLocator, 1500); // Hold for 1.5 seconds
    }

    /**
     * Sends the app to the background for N seconds then returns.
     * Use to test that session is preserved after backgrounding.
     *
     * @param seconds  How long to background the app
     * @return this
     */
    public AndroidHomePage backgroundAndReturn(int seconds) {
        log.info("📱 Android: backgrounding app for {}s...", seconds);
        mobileActions.backgroundApp(seconds);
        return this;
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /**
     * @return true if the home screen has loaded.
     * Check by looking for the search bar — the most reliable indicator.
     */
    public boolean isLoaded() {
        return mobileActions.isDisplayed(AndroidHomeLocators.SEARCH_BAR);
    }

    /**
     * @return true if a specific category name is visible on screen
     * (without scrolling — checks current viewport only)
     */
    public boolean isCategoryVisible(String categoryName) {
        return mobileActions.isDisplayed(
            AndroidHomeLocators.elementByText(categoryName)
        );
    }

    /**
     * @return true if the featured products list is visible
     */
    public boolean isFeaturedListVisible() {
        return mobileActions.isDisplayed(AndroidHomeLocators.FEATURED_LIST);
    }

    /**
     * @return text shown in the search bar (useful to verify it's empty/cleared)
     */
    public String getSearchBarText() {
        return mobileActions.getText(AndroidHomeLocators.SEARCH_BAR);
    }
}
