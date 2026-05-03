package com.ecommerce.locators.web;

import org.openqa.selenium.By;

/**
 * SearchPageLocators — locators for the Search Results page.
 */
public class SearchPageLocators {

    // ── RESULTS GRID ──────────────────────────────────────────────────────────

    // Container holding all product result cards
    public static final By RESULTS_CONTAINER  = By.cssSelector(".search-results");

    // Each individual product card (use findElements to get all)
    public static final By PRODUCT_CARDS      = By.cssSelector(".product-card");

    // Product title inside each card
    public static final By PRODUCT_TITLE      = By.cssSelector(".product-card .product-title");

    // Product price inside each card
    public static final By PRODUCT_PRICE      = By.cssSelector(".product-card .product-price");

    // "No results found" message — assert this is NOT shown for valid searches
    public static final By NO_RESULTS_MESSAGE = By.cssSelector(".no-results-message");

    // ── FILTERS ───────────────────────────────────────────────────────────────

    public static final By FILTER_PANEL      = By.cssSelector(".filter-sidebar");
    public static final By SORT_DROPDOWN     = By.cssSelector("select[name='sort']");
    public static final By PRICE_FILTER_MIN  = By.cssSelector("input[name='priceMin']");
    public static final By PRICE_FILTER_MAX  = By.cssSelector("input[name='priceMax']");

    // ── PAGINATION ────────────────────────────────────────────────────────────

    public static final By NEXT_PAGE_BUTTON  = By.cssSelector(".pagination .next");
    public static final By CURRENT_PAGE      = By.cssSelector(".pagination .active");

    // ── DYNAMIC LOCATOR BUILDER ───────────────────────────────────────────────

    /**
     * Finds a product card by its exact title text.
     * Usage: By loc = SearchPageLocators.productByTitle("12\" Round Plate");
     */
    public static By productByTitle(String title) {
        return By.xpath(".//div[contains(@class,'product-card')]" +
                        "[.//span[normalize-space()='" + title + "']]");
    }
}
