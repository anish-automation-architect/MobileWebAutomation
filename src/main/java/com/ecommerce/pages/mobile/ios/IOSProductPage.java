package com.ecommerce.pages.mobile.ios;

import com.ecommerce.utils.AppiumActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/** IOSProductPage — iOS Product Detail screen. */
public class IOSProductPage {

    private static final By PRODUCT_TITLE   = AppiumBy.accessibilityId("productTitle");
    private static final By PRODUCT_PRICE   = AppiumBy.accessibilityId("productPrice");
    private static final By ADD_TO_CART_BTN = AppiumBy.accessibilityId("addToCartButton");

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;

    public IOSProductPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
    }

    public IOSCartPage addToCart() {
        mobileActions.tap(ADD_TO_CART_BTN);
        return new IOSCartPage(driver);
    }

    public String getProductTitle() { return mobileActions.getText(PRODUCT_TITLE); }
    public String getProductPrice() { return mobileActions.getText(PRODUCT_PRICE); }
    public boolean isLoaded()       { return mobileActions.isDisplayed(ADD_TO_CART_BTN); }
}
