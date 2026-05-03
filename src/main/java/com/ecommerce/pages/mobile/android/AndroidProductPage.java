package com.ecommerce.pages.mobile.android;

import com.ecommerce.utils.AppiumActions;
import com.ecommerce.utils.WaitUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

/**
 * AndroidProductPage — Page Object for Android Product Detail screen.
 *
 * Returned by: AndroidSearchResultPage.tapFirstProduct()
 * Navigates to: AndroidCartPage (after addToCart)
 */
public class AndroidProductPage {

    private static final Logger log = LogManager.getLogger(AndroidProductPage.class);

    private static final By PRODUCT_TITLE    = AppiumBy.accessibilityId("productTitle");
    private static final By PRODUCT_PRICE    = AppiumBy.accessibilityId("productPrice");
    private static final By ADD_TO_CART_BTN  = AppiumBy.accessibilityId("addToCartButton");
    private static final By QUANTITY_STEPPER = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/quantityInput\")"
    );
    private static final By SUCCESS_SNACKBAR = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/snackbarText\")"
    );

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;
    private final WaitUtils     waitUtils;

    public AndroidProductPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
        this.waitUtils     = new WaitUtils(driver);
    }

    /**
     * Taps "Add to Cart" and waits for the success snackbar.
     *
     * @return AndroidCartPage
     */
    public AndroidCartPage addToCart() {
        log.info("🛒 Android: adding product to cart...");
        mobileActions.tap(ADD_TO_CART_BTN);
        // Wait for success confirmation snackbar to appear
        waitUtils.waitForVisible(SUCCESS_SNACKBAR);
        log.info("✅ Product added to cart on Android.");
        return new AndroidCartPage(driver);
    }

    // ── VERIFICATION HELPERS ──────────────────────────────────────────

    /** @return product title text */
    public String getProductTitle() {
        return mobileActions.getText(PRODUCT_TITLE);
    }

    /** @return product price text (e.g., "$12.99") */
    public String getProductPrice() {
        return mobileActions.getText(PRODUCT_PRICE);
    }

    /** @return true if Add to Cart button is visible */
    public boolean isAddToCartVisible() {
        return mobileActions.isDisplayed(ADD_TO_CART_BTN);
    }

// ✅ ADD THIS METHOD
    /**
     * @return true if the product detail screen has loaded.
     * Checks that the Add to Cart button is present — reliable screen indicator.
     */
    public boolean isLoaded() {
        return mobileActions.isDisplayed(ADD_TO_CART_BTN);
    }
}
