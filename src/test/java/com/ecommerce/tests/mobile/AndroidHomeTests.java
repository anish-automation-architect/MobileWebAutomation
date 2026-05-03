package com.ecommerce.tests.mobile;

import com.ecommerce.base.BaseTest;
import com.ecommerce.pages.mobile.android.AndroidCartPage;
import com.ecommerce.pages.mobile.android.AndroidHomePage;
import com.ecommerce.pages.mobile.android.AndroidSearchResultPage;
import com.ecommerce.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * AndroidHomeTests — @Test methods for the Android app Home Screen.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  HOW TO RUN THESE TESTS                                       │
 * │                                                               │
 * │  Prerequisites:                                               │
 * │  1. Start Android emulator in Android Studio                  │
 * │     OR connect a physical Android device via USB              │
 * │  2. Confirm device is visible: run "adb devices" in terminal  │
 * │  3. Start Appium server: run "appium" in terminal             │
 * │  4. Update config.properties with your device name            │
 * │                                                               │
 * │  Then run:  mvn test -Dtest=AndroidHomeTests                  │
 * │  OR right-click testng.xml → Run in IntelliJ                  │
 * └────────────────────────────────────────────────────────────────┘
 *
 * NOTICE: Same structure as web tests — only page objects differ.
 * This consistency is the power of Page Object Model design.
 *
 * HOW testng.xml CONNECTS:
 *   <test name="Android Native Tests">
 *     <parameter name="platform" value="android"/>   ← starts AndroidDriver
 *     <class name="...AndroidHomeTests"/>
 *   </test>
 */
public class AndroidHomeTests extends BaseTest {
    // BaseTest.setUp("android") → DriverFactory.initMobileDriver(ANDROID)
    // BaseTest.tearDown("android") → DriverFactory.quitMobileDriver()


    // ══════════════════════════════════════════════════════════════
    //  APP LAUNCH TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Android app launches to the home screen.
     *
     * GIVEN:  Appium starts the app using appPackage + appActivity
     * WHEN:   App finishes launching
     * THEN:   Home screen is visible (search bar is present)
     *
     * This is always the FIRST test to write — verifies basic setup works.
     */
    @Test(
        description = "Verify Android app launches and shows home screen",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ShowHomeScreen_when_AndroidAppLaunches() {
        // ARRANGE: Create page object with the mobile driver
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // ASSERT: Home screen search bar is the reliable loaded indicator
        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: Android app home screen did not load. " +
            "Check that Appium server is running and device is connected."
        );
    }

    /**
     * TEST: Featured products list is visible on home screen.
     */
    @Test(description = "Verify featured products section is visible on home screen")
    public void should_ShowFeaturedProducts_when_HomeScreenLoads() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // First confirm home screen loaded
        Assert.assertTrue(homePage.isLoaded(), "Pre-condition: home screen must load");

        // Then check featured list
        Assert.assertTrue(
            homePage.isFeaturedListVisible(),
            "❌ FAIL: Featured products list should be visible on home screen"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  SEARCH TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Search returns results on Android.
     *
     * GIVEN:  User is on the home screen
     * WHEN:   They search for "plates"
     * THEN:   Search results screen appears with at least 1 result
     */
    @Test(
        description = "Verify Android search returns results for valid query",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ShowSearchResults_when_ProductSearched() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // ACT: searchFor() handles tap → type → hide keyboard → submit
        AndroidSearchResultPage resultsPage = homePage.searchFor("plates");

        // ASSERT: Results loaded
        Assert.assertTrue(
            resultsPage.isLoaded(),
            "❌ FAIL: Search results screen did not load on Android"
        );

        // ASSERT: Has actual results
        int resultCount = resultsPage.getResultCount();
        Assert.assertTrue(
            resultCount > 0,
            "❌ FAIL: Search for 'plates' should return results. Got: " + resultCount
        );
    }

    /**
     * TEST: Searching with no matches shows no-results message.
     */
    @Test(description = "Verify no results message for unmatched Android search")
    public void should_ShowNoResults_when_InvalidQuerySearched() {
        AndroidHomePage        homePage    = new AndroidHomePage(getMobileDriver());
        AndroidSearchResultPage resultPage = homePage.searchFor("xyzzy_no_match_99999");

        Assert.assertTrue(
            resultPage.isNoResultsDisplayed(),
            "❌ FAIL: No results message should appear for unmatched query"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  NAVIGATION TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Cart screen opens from the home screen bottom navigation.
     *
     * GIVEN:  User is on home screen
     * WHEN:   They tap the Cart tab in the bottom navigation bar
     * THEN:   Cart screen appears
     */
    @Test(description = "Verify cart screen opens from home bottom navigation")
    public void should_OpenCart_when_CartTabTapped() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // Tap Cart tab → navigate to CartPage
        AndroidCartPage cartPage = homePage.goToCart();

        Assert.assertTrue(
            cartPage.isLoaded(),
            "❌ FAIL: Cart screen should load after tapping Cart tab"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  GESTURE TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Swiping the carousel shows the next item without crashing.
     *
     * We don't assert WHICH item appears — that's hard to verify reliably.
     * We assert the app STILL WORKS after swiping (no crash, home screen intact).
     */
    @Test(description = "Verify carousel swipe works without app crash")
    public void should_StayStable_when_CarouselSwiped() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // Swipe left 3 times — fluent chaining
        homePage.swipeCarousel()
                .swipeCarousel()
                .swipeCarousel();

        // Verify app is still on home screen (didn't crash)
        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: App should remain on home screen after carousel swipes"
        );
    }

    /**
     * TEST: Scrolling down loads more content.
     *
     * After scrolling, we can't easily count new items loaded.
     * We assert the app is still responsive — isLoaded() still returns true.
     */
    @Test(description = "Verify home screen remains stable after scrolling")
    public void should_LoadMoreContent_when_HomeScrolledDown() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // Scroll down 3 times
        homePage.loadMoreContent()
                .loadMoreContent()
                .loadMoreContent();

        // Verify app still responds — search bar is still accessible
        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: Home screen should remain functional after scrolling"
        );
    }

    /**
     * TEST: App state is preserved after backgrounding.
     *
     * Background app → wait → return to foreground → verify home screen loads.
     * Tests that Android doesn't kill the app process after 3 seconds.
     */
    @Test(description = "Verify home screen is preserved after backgrounding app")
    public void should_PreserveSession_when_AppBackgrounded() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // Confirm home screen is loaded before backgrounding
        Assert.assertTrue(homePage.isLoaded(), "Pre-condition: home screen must be loaded");

        // Background for 3 seconds then return
        homePage.backgroundAndReturn(3);

        // Verify home screen is still showing (session preserved)
        Assert.assertTrue(
            homePage.isLoaded(),
            "❌ FAIL: Home screen should still be visible after returning from background"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  END-TO-END TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Full Android flow — search → tap result → add to cart.
     *
     * This tests the critical purchase path on Android.
     */
    @Test(description = "End-to-end Android: search product and add to cart")
    public void should_AddProductToCart_when_SearchedAndTapped() {
        AndroidHomePage homePage = new AndroidHomePage(getMobileDriver());

        // Step 1: Search for a product
        AndroidSearchResultPage resultsPage = homePage.searchFor("bowl");
        Assert.assertTrue(resultsPage.getResultCount() > 0,
            "Pre-condition: search must return results");

        // Step 2: Tap the first result
        var productPage = resultsPage.tapFirstProduct();
        Assert.assertTrue(productPage.isLoaded(),
            "Pre-condition: product page must load");

        // Step 3: Add to cart
        AndroidCartPage cartPage = productPage.addToCart();

        // Step 4: Verify cart has 1 item
        Assert.assertEquals(
            cartPage.getItemCount(), 1,
            "❌ FAIL: Cart should contain 1 item after adding from Android"
        );
    }
}
