package com.ecommerce.pages.mobile.android;

import com.ecommerce.utils.AppiumActions;
import com.ecommerce.utils.WaitUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

/**
 * AndroidSearchResultPage — Page Object for Android Search Results screen.
 *
 * Returned by: AndroidHomePage.searchFor(query)
 * Navigates to: AndroidProductPage
 */
public class AndroidSearchResultPage {

    private static final Logger log = LogManager.getLogger(AndroidSearchResultPage.class);

    // ── LOCATORS ──────────────────────────────────────────────────────────────
    private static final By RESULT_LIST = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/searchResultsList\")"
    );
    private static final By RESULT_ITEMS = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/productCard\")"
    );
    private static final By NO_RESULTS_TEXT = AppiumBy.androidUIAutomator(
        "new UiSelector().text(\"No results found\")"
    );
    private static final By FIRST_PRODUCT_TITLE = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/productTitle\").instance(0)"
    );

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;
    private final WaitUtils     waitUtils;

    public AndroidSearchResultPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
        this.waitUtils     = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Taps the first product in the results list.
     *
     * @return AndroidProductPage
     */
    public AndroidProductPage tapFirstProduct() {
        log.info("📱 Tapping first search result...");
        mobileActions.tap(FIRST_PRODUCT_TITLE);
        return new AndroidProductPage(driver);
    }

    /**
     * Taps a product by its exact title text.
     * Uses UiScrollable to scroll to the product if off-screen.
     *
     * @param productTitle  Exact product name as displayed in the app
     * @return AndroidProductPage
     */
    public AndroidProductPage tapProduct(String productTitle) {
        log.info("📱 Tapping product: '{}'", productTitle);
        // Scroll to the product (if needed) and tap it
        mobileActions.androidScrollToText(productTitle).click();
        return new AndroidProductPage(driver);
    }

    /**
     * Scrolls down to load more results (for infinite scroll lists).
     *
     * @return this  For chaining
     */
    public AndroidSearchResultPage loadMore() {
        mobileActions.swipeUp();
        return this;
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /**
     * @return number of product cards currently visible on screen
     * Note: infinite scroll lists may show more after scrolling
     */
    public int getResultCount() {
        return driver.findElements(RESULT_ITEMS).size();
    }

    /**
     * @return true if "No results found" text is visible
     */
    public boolean isNoResultsDisplayed() {
        return mobileActions.isDisplayed(NO_RESULTS_TEXT);
    }

    /**
     * @return true if the results list is visible (page loaded)
     */
    public boolean isLoaded() {
        return mobileActions.isDisplayed(RESULT_LIST);
    }
}
