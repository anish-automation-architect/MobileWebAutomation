package com.ecommerce.pages.mobile.ios;

import com.ecommerce.utils.AppiumActions;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/** IOSSearchResultPage — iOS Search Results screen. */
public class IOSSearchResultPage {

    private static final By RESULT_CELLS = AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeCell'"
    );
    private static final By NO_RESULTS = AppiumBy.iOSNsPredicateString(
        "type == 'XCUIElementTypeStaticText' AND value == 'No results found'"
    );

    private final AppiumDriver  driver;
    private final AppiumActions mobileActions;

    public IOSSearchResultPage(AppiumDriver driver) {
        this.driver        = driver;
        this.mobileActions = new AppiumActions(driver);
    }

    public IOSProductPage tapFirstResult() {
        mobileActions.tap(RESULT_CELLS);
        return new IOSProductPage(driver);
    }

    public int getResultCount() {
        return driver.findElements(RESULT_CELLS).size();
    }

    public boolean isNoResultsDisplayed() {
        return mobileActions.isDisplayed(NO_RESULTS);
    }

    public boolean isLoaded() {
        return driver.findElements(RESULT_CELLS).size() > 0
            || mobileActions.isDisplayed(NO_RESULTS);
    }
}
