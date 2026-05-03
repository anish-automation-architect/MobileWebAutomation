package com.ecommerce.pages.mobile.android;

import com.ecommerce.utils.AppiumActions;
import com.ecommerce.utils.WaitUtils;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;

/**
 * AndroidCartPage — Page Object for Android Cart screen.
 *
 * Returned by: AndroidHomePage.goToCart() or AndroidProductPage.addToCart()
 */
public class AndroidCartPage {

    private static final Logger log = LogManager.getLogger(AndroidCartPage.class);

    private static final By CART_TITLE       = AppiumBy.accessibilityId("cartTitle");
    private static final By CART_ITEMS       = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/cartItem\")"
    );
    private static final By SUBTOTAL         = AppiumBy.androidUIAutomator(
        "new UiSelector().resourceId(\"com.restaurantware.app:id/cartSubtotal\")"
    );
    private static final By CHECKOUT_BUTTON  = AppiumBy.accessibilityId("checkoutButton");
    private static final By EMPTY_CART_MSG   = AppiumBy.androidUIAutomator(
        "new UiSelector().text(\"Your cart is empty\")"
    );

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;
    private final WaitUtils     waitUtils;

    public AndroidCartPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
        this.waitUtils     = new WaitUtils(driver);
    }

    // ── ACTIONS ───────────────────────────────────────────────────

    /** Taps the Checkout button */
    public void tapCheckout() {
        log.info("💳 Android: tapping checkout...");
        mobileActions.tap(CHECKOUT_BUTTON);
    }

    // ── VERIFICATION HELPERS ──────────────────────────────────────

    /** @return true if the cart screen has loaded */
    public boolean isLoaded() {
        return mobileActions.isDisplayed(CART_TITLE);
    }

    /** @return number of items in the cart */
    public int getItemCount() {
        return driver.findElements(CART_ITEMS).size();
    }

    /** @return subtotal price text */
    public String getSubtotal() {
        return mobileActions.getText(SUBTOTAL);
    }

    /** @return true if cart is empty */
    public boolean isCartEmpty() {
        return mobileActions.isDisplayed(EMPTY_CART_MSG);
    }
}
