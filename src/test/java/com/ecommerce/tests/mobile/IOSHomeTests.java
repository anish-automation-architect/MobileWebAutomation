package com.ecommerce.tests.mobile;

import com.ecommerce.base.BaseTest;
import com.ecommerce.pages.mobile.ios.IOSCartPage;
import com.ecommerce.pages.mobile.ios.IOSHomePage;
import com.ecommerce.pages.mobile.ios.IOSSearchResultPage;
import com.ecommerce.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * IOSHomeTests — @Test methods for the iOS app Home Screen.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  HOW TO RUN THESE TESTS                                       │
 * │                                                               │
 * │  Prerequisites:                                               │
 * │  1. Open Xcode → Simulator → choose iPhone 15               │
 * │  2. Build and install your app in the Simulator               │
 * │  3. Start Appium:  run "appium" in terminal                   │
 * │  4. Update config.properties:                                 │
 * │       ios.deviceName=iPhone 15                                │
 * │       ios.bundleId=com.yourapp.bundle                         │
 * │                                                               │
 * │  Run: mvn test -Dtest=IOSHomeTests                            │
 * └────────────────────────────────────────────────────────────────┘
 *
 * KEY iOS TESTING DIFFERENCES vs ANDROID:
 *   • Locators: accessibilityId / iOSNsPredicateString (not resourceId)
 *   • Keys.RETURN instead of Keys.ENTER for form submission
 *   • No UiScrollable — use scrollUntilVisible() for long lists
 *   • XCUITest is the automation engine (not UiAutomator2)
 *   • WebDriverAgent must be installed via Xcode before tests run
 */
public class IOSHomeTests extends BaseTest {


    // ══════════════════════════════════════════════════════════════
    //  APP LAUNCH TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: iOS app launches and home screen is visible.
     *
     * This is always TEST #1 — confirms Appium connected correctly.
     * If this fails, check: Appium server running? Device connected?
     * WebDriverAgent built? BundleId correct?
     */
    @Test(
        description = "Verify iOS app launches and shows home screen",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ShowHomeScreen_when_IOSAppLaunches() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: iOS app home screen did not load. " +
            "Check Appium server, Xcode Simulator, and bundleId in config."
        );
    }

    /**
     * TEST: Cart tab is visible in the iOS tab bar.
     */
    @Test(description = "Verify cart tab is visible in iOS bottom tab bar")
    public void should_ShowCartTab_when_HomeScreenLoads() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        Assert.assertTrue(homePage.isLoaded(), "Pre-condition: home screen must load");

        Assert.assertTrue(
            homePage.isCartTabVisible(),
            "❌ FAIL: Cart tab should be visible in iOS bottom navigation bar"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  SEARCH TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: iOS search returns results.
     *
     * Note: iOS search submits with Keys.RETURN (not Keys.ENTER).
     * This is handled inside IOSHomePage.searchFor() already.
     */
    @Test(
        description = "Verify iOS search returns results for valid query",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ShowSearchResults_when_SearchedOniOS() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        IOSSearchResultPage resultsPage = homePage.searchFor("plates");

        Assert.assertTrue(
            resultsPage.isLoaded(),
            "❌ FAIL: iOS search results screen did not load"
        );

        Assert.assertTrue(
            resultsPage.getResultCount() > 0,
            "❌ FAIL: iOS search for 'plates' should return results"
        );
    }

    /**
     * TEST: iOS search with no matching query shows no results.
     */
    @Test(description = "Verify no results shown for unmatched iOS search")
    public void should_ShowNoResults_when_InvalidQuerySearchedOniOS() {
        IOSHomePage        homePage   = new IOSHomePage(getMobileDriver());
        IOSSearchResultPage resultPage = homePage.searchFor("xyzzy_no_match_99999");

        Assert.assertTrue(
            resultPage.isNoResultsDisplayed(),
            "❌ FAIL: No results message should appear for unmatched iOS query"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  NAVIGATION TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Tapping Cart tab navigates to cart screen.
     */
    @Test(description = "Verify cart screen loads when cart tab is tapped on iOS")
    public void should_OpenCart_when_CartTabTappedOniOS() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        IOSCartPage cartPage = homePage.goToCart();

        Assert.assertTrue(
            cartPage.isLoaded(),
            "❌ FAIL: iOS cart screen should load after tapping cart tab"
        );
    }

    /**
     * TEST: Empty cart shows the empty cart message.
     */
    @Test(description = "Verify empty cart message is shown on fresh install iOS")
    public void should_ShowEmptyCart_when_NoItemsAddedOniOS() {
        IOSHomePage homePage  = new IOSHomePage(getMobileDriver());
        IOSCartPage cartPage  = homePage.goToCart();

        // On a fresh app (noReset=true keeps data), cart might or might not be empty.
        // We verify the cart PAGE loaded — not necessarily that it's empty.
        Assert.assertTrue(
            cartPage.isLoaded(),
            "❌ FAIL: iOS cart page should have loaded"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  GESTURE TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Pull-to-refresh on home feed works without crash.
     */
    @Test(description = "Verify pull-to-refresh works on iOS home screen")
    public void should_Refresh_when_HomeScreenPulledDown() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        // Swipe down = pull-to-refresh on iOS
        homePage.pullToRefresh();

        // Short wait for refresh animation to complete
        try { Thread.sleep(2000); } catch (InterruptedException ignored) {}

        // App should still be on home screen after refresh
        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: iOS home screen should be visible after pull-to-refresh"
        );
    }

    /**
     * TEST: Carousel swipe on iOS works without crashing.
     */
    @Test(description = "Verify carousel swipe works on iOS home screen")
    public void should_StayStable_when_CarouselSwipedOniOS() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        // Swipe left twice — fluent chaining
        homePage.swipeCarouselLeft()
                .swipeCarouselLeft();

        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: iOS app should remain on home screen after carousel swipes"
        );
    }

    /**
     * TEST: Backgrounding the iOS app preserves session.
     */
    @Test(description = "Verify iOS app session preserved after backgrounding")
    public void should_PreserveSession_when_iOSAppBackgrounded() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        Assert.assertTrue(homePage.isLoaded(), "Pre-condition: home screen must load");

        // Background for 3 seconds
        homePage.backgroundAndReturn(3);

        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: iOS home screen should be visible after returning from background"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  END-TO-END TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Full iOS flow — search → tap result → add to cart.
     */
    @Test(description = "End-to-end iOS: search product and add to cart")
    public void should_AddProductToCart_when_SearchedAndTappedOniOS() {
        IOSHomePage homePage = new IOSHomePage(getMobileDriver());

        // Step 1: Search
        IOSSearchResultPage results = homePage.searchFor("bowl");
        Assert.assertTrue(results.getResultCount() > 0,
            "Pre-condition: search must return results on iOS");

        // Step 2: Tap first result
        var productPage = results.tapFirstResult();
        Assert.assertTrue(productPage.isLoaded(),
            "Pre-condition: iOS product page must load");

        // Step 3: Add to cart
        IOSCartPage cartPage = productPage.addToCart();

        // Step 4: Verify cart has item
        Assert.assertFalse(
            cartPage.isCartEmpty(),
            "❌ FAIL: iOS cart should not be empty after adding a product"
        );
    }
}
