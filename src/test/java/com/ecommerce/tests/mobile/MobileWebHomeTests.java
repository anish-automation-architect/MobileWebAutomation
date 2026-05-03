package com.ecommerce.tests.mobile;

import com.ecommerce.base.BaseTest;
import com.ecommerce.pages.web.HomePage;
import com.ecommerce.pages.web.SearchPage;
import com.ecommerce.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * MobileWebHomeTests — Tests for the website running in a mobile browser.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  WHAT IS "MOBILE WEB" TESTING?                                │
 * │                                                               │
 * │  Mobile Web = opening your WEBSITE in Chrome or Safari        │
 * │  on a real Android/iOS device (not a native app).             │
 * │                                                               │
 * │  HOW IT WORKS IN THIS FRAMEWORK:                              │
 * │  • DriverFactory creates AndroidDriver with                   │
 * │    browserName=Chrome capability                              │
 * │  • Appium opens Chrome on the emulator/device                 │
 * │  • The driver behaves like a WebDriver — Selenium locators!   │
 * │                                                               │
 * │  KEY INSIGHT: We REUSE the same web page objects (HomePage,   │
 * │  SearchPage) because the HTML is the same — only the          │
 * │  rendering device is different!                               │
 * └────────────────────────────────────────────────────────────────┘
 *
 * testng.xml:
 *   <test name="Mobile Web Tests">
 *     <parameter name="platform" value="mobile_web"/>
 *     <class name="...MobileWebHomeTests"/>
 *   </test>
 */
public class MobileWebHomeTests extends BaseTest {

    // ══════════════════════════════════════════════════════════════
    //  PAGE LOAD TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Website loads in mobile Chrome.
     *
     * GIVEN:  Appium opens Chrome on the Android emulator
     *         and navigates to restaurantware.com
     * WHEN:   Page finishes loading
     * THEN:   Site logo is visible (confirms page loaded correctly)
     */
    @Test(
        description = "Verify website loads correctly in mobile Chrome",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_LoadWebsite_when_OpenedInMobileChrome() {
        // NOTICE: We use the SAME web page object as desktop tests!
        // getMobileDriver() returns AppiumDriver, but
        // HomePage accepts WebDriver — AppiumDriver extends it.
        HomePage homePage = new HomePage(getMobileDriver());

        Assert.assertTrue(
            homePage.isLogoVisible(),
            "❌ FAIL: Website logo should be visible in mobile Chrome browser"
        );
    }

    /**
     * TEST: Page title is correct in mobile browser.
     */
    @Test(description = "Verify page title is correct in mobile Chrome")
    public void should_ShowCorrectTitle_when_MobileWebLoads() {
        HomePage homePage = new HomePage(getMobileDriver());

        String title = homePage.getPageTitle();

        Assert.assertTrue(
            title.toLowerCase().contains("restaurantware"),
            "❌ FAIL: Mobile web page title should contain 'restaurantware'. Got: " + title
        );
    }

    /**
     * TEST: Categories are visible in the mobile browser.
     *
     * WHY THIS MATTERS:
     *   The mobile responsive layout might hide categories behind a hamburger menu.
     *   This test verifies category cards are STILL visible without interaction.
     */
    @Test(description = "Verify categories are visible in mobile browser")
    public void should_ShowCategories_when_MobileWebHomeLoads() {
        HomePage homePage = new HomePage(getMobileDriver());

        int categoryCount = homePage.getCategoryCount();

        // Mobile layout might show fewer categories than desktop
        Assert.assertTrue(
            categoryCount >= 1,
            "❌ FAIL: At least 1 category should be visible in mobile browser. Found: " + categoryCount
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  SEARCH TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Search works in mobile Chrome.
     *
     * The search bar behaves the same on mobile web — same HTML input.
     * We use the EXACT same HomePage and SearchPage objects as desktop.
     */
    @Test(
        description = "Verify search returns results in mobile Chrome browser",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ShowResults_when_SearchedInMobileChrome() {
        HomePage   homePage   = new HomePage(getMobileDriver());
        SearchPage resultPage = homePage.searchFor("plates");

        int resultCount = resultPage.getResultCount();

        Assert.assertTrue(
            resultCount > 0,
            "❌ FAIL: Mobile Chrome search for 'plates' should return results. Got: " + resultCount
        );
    }

    /**
     * TEST: Invalid search shows no results in mobile browser.
     */
    @Test(description = "Verify no results message in mobile Chrome for invalid query")
    public void should_ShowNoResults_when_InvalidSearchInMobileChrome() {
        HomePage   homePage   = new HomePage(getMobileDriver());
        SearchPage resultPage = homePage.searchFor("xyzzy_no_match_99999");

        Assert.assertTrue(
            resultPage.isNoResultsShown(),
            "❌ FAIL: No results message should appear in mobile Chrome for unmatched query"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  NAVIGATION TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Cart opens in mobile browser.
     *
     * On mobile web, cart might be a slide-out drawer or a full page.
     * We verify the cart page loads — layout details are not tested here.
     */
    @Test(description = "Verify cart opens in mobile Chrome browser")
    public void should_OpenCart_when_CartIconTappedInMobileChrome() {
        HomePage homePage = new HomePage(getMobileDriver());

        var cartPage = homePage.openCart();

        Assert.assertTrue(
            cartPage.isLoaded(),
            "❌ FAIL: Cart page should load when cart icon is tapped in mobile Chrome"
        );
    }

    /**
     * TEST: Login page opens in mobile browser.
     */
    @Test(description = "Verify login page opens in mobile Chrome")
    public void should_OpenLoginPage_when_LoginLinkTappedInMobileChrome() {
        HomePage  homePage  = new HomePage(getMobileDriver());
        var       loginPage = homePage.goToLogin();

        Assert.assertTrue(
            loginPage.isOnLoginPage(),
            "❌ FAIL: Login page should load in mobile Chrome when Login is tapped"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  RESPONSIVE DESIGN TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: URL is correct after navigation (no desktop redirects).
     *
     * Some sites redirect mobile users to "m.website.com".
     * This test confirms we're on the correct URL.
     */
    @Test(description = "Verify correct URL is loaded in mobile Chrome")
    public void should_LoadCorrectUrl_when_MobileWebOpens() {
        HomePage homePage   = new HomePage(getMobileDriver());
        String   currentUrl = homePage.getCurrentUrl();

        Assert.assertFalse(
            currentUrl.isEmpty(),
            "❌ FAIL: URL should not be empty in mobile Chrome"
        );

        // Verify we didn't get redirected away from the main domain
        Assert.assertTrue(
            currentUrl.contains("restaurantware.com"),
            "❌ FAIL: URL should contain restaurantware.com. Got: " + currentUrl
        );
    }

    /**
     * TEST: End-to-end mobile web purchase path.
     *
     * Proves the full search → product → cart flow works on mobile Chrome.
     * Uses IDENTICAL page objects as the desktop end-to-end test.
     */
    @Test(description = "End-to-end mobile web: search product and add to cart")
    public void should_AddToCart_when_SearchedAndSelectedInMobileChrome() {
        HomePage homePage = new HomePage(getMobileDriver());

        // Step 1: Search (reusing web page object)
        SearchPage searchPage = homePage.searchFor("bowl");
        Assert.assertTrue(searchPage.getResultCount() > 0,
            "Pre-condition: search must return results on mobile Chrome");

        // Step 2: Click first product (same web page object)
        var productPage = searchPage.clickFirstProduct();
        Assert.assertFalse(productPage.getProductTitle().isEmpty(),
            "Pre-condition: product page must load in mobile Chrome");

        // Step 3: Add to cart
        var cartPage = productPage.addToCart();

        // Step 4: Verify cart has 1 item
        Assert.assertEquals(
            cartPage.getItemCount(), 1,
            "❌ FAIL: Mobile Chrome cart should contain 1 item after adding"
        );
    }
}
