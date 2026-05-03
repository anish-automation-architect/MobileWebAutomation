package com.ecommerce.pages.mobile.ios;

import com.ecommerce.utils.AppiumActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/** IOSCartPage — iOS Cart screen. */
public class IOSCartPage {

    private static final By CART_TITLE      = AppiumBy.accessibilityId("Cart");
    private static final By CART_ITEMS      = AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeCell' AND name CONTAINS 'cartItem'"
    );
    private static final By CHECKOUT_BTN    = AppiumBy.accessibilityId("checkoutButton");
    private static final By EMPTY_CART_TEXT = AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeStaticText' AND value == 'Your cart is empty'"
    );

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;

    public IOSCartPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
    }

    public void tapCheckout() {
        mobileActions.tap(CHECKOUT_BTN);
    }

    public boolean isLoaded()      { return mobileActions.isDisplayed(CART_TITLE); }
    public boolean isCartEmpty()   { return mobileActions.isDisplayed(EMPTY_CART_TEXT); }
    public int     getItemCount()  { return driver.findElements(CART_ITEMS).size(); }
}
