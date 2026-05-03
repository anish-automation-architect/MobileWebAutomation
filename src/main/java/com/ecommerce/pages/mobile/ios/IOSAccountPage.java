package com.ecommerce.pages.mobile.ios;

import com.ecommerce.utils.AppiumActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/** IOSAccountPage — iOS Account / Profile screen. */
public class IOSAccountPage {

    private static final By ACCOUNT_TITLE = AppiumBy.accessibilityId("accountTitle");
    private static final By LOGOUT_BTN    = AppiumBy.accessibilityId("logoutButton");
    private static final By USER_NAME     = AppiumBy.accessibilityId("userName");

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;

    public IOSAccountPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
    }

    public String getUserName()  { return mobileActions.getText(USER_NAME); }
    public boolean isLoaded()    { return mobileActions.isDisplayed(ACCOUNT_TITLE); }

    public IOSHomePage logout() {
        mobileActions.tap(LOGOUT_BTN);
        return new IOSHomePage(driver);
    }
}
