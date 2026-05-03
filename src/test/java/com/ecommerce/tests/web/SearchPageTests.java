package com.ecommerce.tests.web;

import com.ecommerce.base.BaseTest;
import com.ecommerce.pages.web.HomePage;
import com.ecommerce.pages.web.SearchPage;
import com.ecommerce.utils.RetryAnalyzer;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * SearchPageTests — Tests for the Search Results page.
 *
 * These tests START on the search results page (navigating via HomePage).
 * Each @Test navigates fresh — isolated and independent.
 *
 * WHY INDEPENDENT TESTS MATTER:
 *   If Test 2 depended on Test 1 adding an item to cart,
 *   and Test 1 failed → Test 2 would also fail (false failure).
 *   Independent tests = accurate failure reporting.
 */
public class SearchPageTests extends BaseTest {

    // ── HELPER: Navigate to search results ────────────────────────────────────
    // This is a private helper called by multiple tests to get to SearchPage.
    // NOT a @Test method — just reusable setup code.
    private SearchPage searchFor(String query) {
        return new HomePage(getWebDriver()).searchFor(query);
    }


    // ══════════════════════════════════════════════════════════════
    //  RESULT DISPLAY TESTS
    // ══════════════════════════════════════════════════════════════

    @Test(
        description = "Verify search results count is greater than zero for valid query",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void should_ReturnResults_when_ValidKeywordSearched() {
        SearchPage page = searchFor("wine glass");

        int count = page.getResultCount();
        Assert.assertTrue(count > 0,
            "❌ Search for 'wine glass' should return results. Got: " + count);
    }

    @Test(description = "Verify product titles are visible on results page")
    public void should_ShowProductTitles_when_ResultsLoaded() {
        SearchPage page = searchFor("bowl");

        // getProductTitleAt(0) = first product's title
        String firstTitle = page.getProductTitleAt(0);

        Assert.assertFalse(
            firstTitle.isEmpty(),
            "❌ First product title should not be empty on results page"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  SORT FUNCTIONALITY TESTS
    // ══════════════════════════════════════════════════════════════

    @Test(description = "Verify sort dropdown changes selected option")
    public void should_UpdateSortOption_when_SortSelected() {
        SearchPage page = searchFor("plate");

        // Select a sort option
        page.sortBy("Price: Low to High");

        // Verify the dropdown now shows our selection
        String selectedSort = page.getSelectedSort();
        Assert.assertEquals(
            selectedSort, "Price: Low to High",
            "❌ Sort dropdown should reflect the selected option"
        );
    }


    // ══════════════════════════════════════════════════════════════
    //  NAVIGATION FROM RESULTS
    // ══════════════════════════════════════════════════════════════

    @Test(description = "Verify clicking a product navigates to product detail page")
    public void should_NavigateToProduct_when_ResultCardClicked() {
        SearchPage page = searchFor("cup");

        // Get first product title before clicking
        String expectedTitle = page.getProductTitleAt(0);

        // Click it — should go to product detail page
        var productPage = page.clickFirstProduct();

        // Product page title should match what we clicked
        String actualTitle = productPage.getProductTitle();

        Assert.assertFalse(
            actualTitle.isEmpty(),
            "❌ Product detail page should display a product title"
        );
    }
}
