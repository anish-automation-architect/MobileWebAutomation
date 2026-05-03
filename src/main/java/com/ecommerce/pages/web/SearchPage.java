package com.ecommerce.pages.web;

import com.ecommerce.locators.web.SearchPageLocators;
import com.ecommerce.utils.SeleniumActions;
import com.ecommerce.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * SearchPage — Page Object for the Search Results page.
 *
 * Returned by: HomePage.searchFor("query")
 * Navigates to: ProductPage (when a result is clicked)
 */
public class SearchPage {

    private static final Logger log = LogManager.getLogger(SearchPage.class);

    private final WebDriver       driver;
    private final SeleniumActions actions;
    private final WaitUtils       waitUtils;

    public SearchPage(WebDriver driver) {
        this.driver    = driver;
        this.actions   = new SeleniumActions(driver);
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Clicks the first product in the search results.
     *
     * @return ProductPage — we navigate to the product detail page
     */
    public ProductPage clickFirstProduct() {
        log.info("🛍️ Clicking first search result...");
        // Wait for results to appear first
        waitUtils.waitForVisible(SearchPageLocators.PRODUCT_CARDS);
        // Click the first product card
        List<WebElement> products = actions.findAll(SearchPageLocators.PRODUCT_CARDS);
        if (products.isEmpty()) {
            throw new RuntimeException("No products found on search results page!");
        }
        products.get(0).click();
        return new ProductPage(driver);
    }

    /**
     * Clicks a product by its exact title text.
     * Uses a dynamic locator built from the product title.
     *
     * @param productTitle  Exact product name (e.g., "12\" White Round Plate")
     * @return ProductPage
     */
    public ProductPage clickProduct(String productTitle) {
        log.info("🛍️ Clicking product: '{}'", productTitle);
        actions.click(SearchPageLocators.productByTitle(productTitle));
        return new ProductPage(driver);
    }

    /**
     * Sorts results using the sort dropdown.
     *
     * @param sortOption  Visible text in sort dropdown (e.g., "Price: Low to High")
     * @return this  For chaining
     */
    public SearchPage sortBy(String sortOption) {
        log.info("🔃 Sorting by: '{}'", sortOption);
        actions.selectByText(SearchPageLocators.SORT_DROPDOWN, sortOption);
        // Wait for results to reload after sort
        waitUtils.waitForPageLoad();
        return this;
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /**
     * @return number of product cards shown on the results page
     * Assert: Assert.assertTrue(page.getResultCount() > 0, "...")
     */
    public int getResultCount() {
        // Wait briefly for results to appear
        try {
            waitUtils.waitForVisible(SearchPageLocators.RESULTS_CONTAINER);
        } catch (Exception e) {
            return 0; // Results container never appeared
        }
        return actions.getCount(SearchPageLocators.PRODUCT_CARDS);
    }

    /**
     * @return true if the "No results found" message is shown
     * Assert: Assert.assertFalse(page.isNoResultsShown(), "...")
     */
    public boolean isNoResultsShown() {
        return actions.isDisplayed(SearchPageLocators.NO_RESULTS_MESSAGE);
    }

    /**
     * Gets the title of the product at the given index (0-based).
     * @param index  0 = first product, 1 = second, etc.
     */
    public String getProductTitleAt(int index) {
        List<WebElement> titles = actions.findAll(SearchPageLocators.PRODUCT_TITLE);
        if (index >= titles.size()) {
            throw new RuntimeException("Product index " + index + " out of range. Found: " + titles.size());
        }
        return titles.get(index).getText().trim();
    }

    /** @return the currently selected sort option text */
    public String getSelectedSort() {
        return actions.getSelectedText(SearchPageLocators.SORT_DROPDOWN);
    }
}
