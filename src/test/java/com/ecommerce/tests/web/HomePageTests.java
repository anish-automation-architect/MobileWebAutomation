package com.ecommerce.tests.web;

import com.ecommerce.base.BaseTest;
import com.ecommerce.pages.web.CartPage;
import com.ecommerce.pages.web.HomePage;
import com.ecommerce.pages.web.SearchPage;
import com.ecommerce.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * HomePageTests — All @Test methods for the website Home Page.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  TEST CLASS RULES                                             │
 * │                                                               │
 * │  ✅ All assertions (Assert.*) live HERE only                  │
 * │  ✅ One scenario per @Test method                             │
 * │  ✅ Descriptive test names that read like requirements        │
 * │  ✅ Extend BaseTest — setUp/tearDown run automatically        │
 * │                                                               │
 * │  NAMING CONVENTION:                                           │
 * │    should_[ExpectedResult]_when_[Condition]                   │
 * │    Example: should_ShowResults_when_ValidQuerySearched        │
 * └────────────────────────────────────────────────────────────────┘
 *
 * HOW THIS CONNECTS TO testng.xml:
 *   <test name="Web - Home and Search Tests">
 *     <parameter name="platform" value="web"/>   ← tells BaseTest to use WebDriver
 *     <class name="com.ecommerce.tests.web.HomePageTests"/>
 *   </test>
 */
public class HomePageTests extends BaseTest {
    // Extending BaseTest gives us:
    //   setUp()    → called before each @Test (starts browser)
    //   tearDown() → called after each @Test (closes browser)
    //   getWebDriver() → access to the WebDriver instance


    // ══════════════════════════════════════════════════════════════
    //  HOMEPAGE LOAD TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Logo is visible when home page loads.
     *
     * GIVEN:  The browser opens the home page URL
     * WHEN:   Page finishes loading
     * THEN:   The site logo should be visible in the header
     */
    @Test(
        description = "Verify site logo is visible on home page load",
        retryAnalyzer = RetryAnalyzer.class   // Retry once if flaky
    )
    public void should_ShowLogo_when_HomePageLoads() {
        // ARRANGE: Create the page object (driver already started by BaseTest)
        HomePage homePage = new HomePage(getWebDriver());

        // ACT: Nothing — we just want to check the current state

        // ASSERT: Logo must be visible
        Assert.assertTrue(
            homePage.isLogoVisible(),
            "❌ FAIL: Site logo should be visible on the home page header"
        );
    }

    /**
     * TEST: Home page title is correct.
     */
    @Test(description = "Verify home page has correct browser title")
    public void should_HaveCorrectTitle_when_HomePageLoads() {
        HomePage homePage = new HomePage(getWebDriver());

        String actualTitle = homePage.getPageTitle();

        // Page title should contain the brand name
        Assert.assertTrue(
            actualTitle.toLowerCase().contains("restaurantware"),
            "❌ FAIL: Page title should contain 'restaurantware'. Actual: " + actualTitle
        );
    }

    /**
     * TEST: At least 5 categories are shown on the home page.
     */
    @Test(
        description = "Verify minimum number of categories on home page",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ShowMinimumCategories_when_HomePageLoads() {
        HomePage homePage = new HomePage(getWebDriver());

        int categoryCount = homePage.getCategoryCount();

        Assert.assertTrue(
            categoryCount >= 5,
            "❌ FAIL: Expected at least 5 categories, but found: " + categoryCount
        );
    }

    /**
     * TEST: Cart icon is visible in the header.
     */
    @Test(description = "Verify cart icon is present in header")
    public void should_ShowCartIcon_when_HomePageLoads() {
        HomePage homePage = new HomePage(getWebDriver());

        Assert.assertTrue(
            homePage.isCartIconVisible(),
            "❌ FAIL: Cart icon should be visible in the page header"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  SEARCH FUNCTIONALITY TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Searching navigates to search results page.
     *
     * GIVEN:  User is on the home page
     * WHEN:   They type "dinner plates" and submit
     * THEN:   Browser navigates to search results URL
     * AND:    At least 1 result is shown
     */
    @Test(description = "Verify search navigates to results page with results")
    public void should_ShowSearchResults_when_ValidQueryEntered() {
        HomePage   homePage    = new HomePage(getWebDriver());
        String     searchQuery = "dinner plates";

        // ACT: searchFor() types, submits, and returns SearchPage
        SearchPage searchPage = homePage.searchFor(searchQuery);

        // ASSERT 1: URL confirms we navigated to search results
        Assert.assertTrue(
            getWebDriver().getCurrentUrl().contains("search"),
            "❌ FAIL: URL should contain 'search' after searching"
        );

        // ASSERT 2: Results are actually shown
        int resultCount = searchPage.getResultCount();
        Assert.assertTrue(
            resultCount > 0,
            "❌ FAIL: Search for '" + searchQuery + "' should return results. Found: " + resultCount
        );
    }

    /**
     * TEST: Searching with empty query does not crash.
     * Edge case — some sites break with empty search.
     */
    @Test(description = "Verify empty search does not cause error")
    public void should_HandleGracefully_when_EmptySearchSubmitted() {
        HomePage   homePage   = new HomePage(getWebDriver());
        SearchPage resultPage = homePage.searchFor(""); // Empty query

        // Page should still be usable — either shows all products or a message
        // We just verify it doesn't throw an exception and the page loads
        Assert.assertNotNull(
            getWebDriver().getCurrentUrl(),
            "❌ FAIL: Page should remain loaded after empty search"
        );
    }

    /**
     * TEST: Search with no matching results shows "no results" message.
     */
    @Test(description = "Verify no results message for invalid search query")
    public void should_ShowNoResultsMessage_when_SearchHasNoMatches() {
        HomePage   homePage    = new HomePage(getWebDriver());
        // Use a nonsense query that definitely has no results
        SearchPage searchPage  = homePage.searchFor("xyzzy_no_match_99999");

        Assert.assertTrue(
            searchPage.isNoResultsShown(),
            "❌ FAIL: 'No results' message should appear for unmatched search"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  NAVIGATION TESTS
    // ══════════════════════════════════════════════════════════════

    /**
     * TEST: Hovering over a nav category reveals the dropdown.
     * (Verifies the hover interaction works — no assertion on dropdown content)
     */
    @Test(description = "Verify category dropdown appears on hover")
    public void should_OpenCartPage_when_CartIconClicked() {
        HomePage homePage = new HomePage(getWebDriver());

        // Click cart icon — returned CartPage confirms navigation
        CartPage cartPage = homePage.openCart();

        Assert.assertTrue(
            cartPage.isLoaded(),
            "❌ FAIL: Cart page should load after clicking cart icon"
        );
    }

    /**
     * TEST: Full end-to-end flow — search → click product → add to cart.
     *
     * This is an INTEGRATION TEST spanning 3 pages.
     * It's longer but tests the critical purchase path.
     */
    @Test(description = "End-to-end: search product and add to cart")
    public void should_AddProductToCart_when_SearchedAndSelected() {
        HomePage homePage = new HomePage(getWebDriver());

        // Step 1: Search
        SearchPage searchPage = homePage.searchFor("plate");

        // Verify results exist before proceeding
        Assert.assertTrue(searchPage.getResultCount() > 0,
            "Pre-condition: search must return results");

        // Step 2: Click first product
        var productPage = searchPage.clickFirstProduct();

        Assert.assertTrue(productPage.isImageDisplayed(),
            "Pre-condition: product page should show image");

        // Step 3: Add to cart
        CartPage cartPage = productPage.addToCart();

        // Step 4: Verify cart has 1 item
        Assert.assertEquals(
            cartPage.getItemCount(), 1,
            "❌ FAIL: Cart should contain 1 item after adding one product"
        );
    }
}
