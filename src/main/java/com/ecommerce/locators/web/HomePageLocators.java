package com.ecommerce.locators.web;

import org.openqa.selenium.By;

/**
 * HomePageLocators — ALL element locators for the Home Page.
 *
 * ┌───────────────────────────────────────────────────────────────┐
 * │  WHY SEPARATE LOCATORS FROM PAGE LOGIC?                       │
 * │                                                               │
 * │  When a developer renames a CSS class or changes an ID:       │
 * │    BEFORE: hunt through 20 page classes to fix locators       │
 * │    AFTER:  update this ONE file — page logic untouched        │
 * │                                                               │
 * │  Locator = WHAT to find                                       │
 * │  Page    = HOW to interact with it                            │
 * └───────────────────────────────────────────────────────────────┘
 *
 * LOCATOR PRIORITY (best → worst for stability):
 *   1. By.id()              → Most reliable. Unique per page.
 *   2. By.name()            → Good for form inputs.
 *   3. By.cssSelector()     → Fast and readable. PREFERRED over XPath.
 *   4. By.xpath()           → Flexible but fragile — last resort only.
 *   5. By.linkText()        → Only for exact anchor text.
 *
 * NAMING CONVENTION: UPPER_SNAKE_CASE for all static final locators.
 * All fields are public static final — use as: HomePageLocators.SEARCH_INPUT
 */
public class HomePageLocators {

    // ── NAVIGATION ────────────────────────────────────────────────────────────

    // Main search bar at the top. type='search' is stable — unlikely to change.
    public static final By SEARCH_INPUT  = By.cssSelector("input[type='search']");

    // Search submit button
    public static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");

    // Site logo — clicking it navigates back to home
    public static final By LOGO = By.cssSelector(".header-logo a");

    // ── CATEGORY SECTION ──────────────────────────────────────────────────────

    // All category cards on home page (returns List<WebElement> with findElements)
    public static final By CATEGORY_ITEMS     = By.cssSelector(".category-card");
    public static final By FIRST_CATEGORY     = By.cssSelector(".category-card:first-child");

    // ── SHOPPING CART ─────────────────────────────────────────────────────────

    // data-testid is set by developers for test stability — prefer these!
    public static final By CART_ICON         = By.cssSelector("[data-testid='cart-icon']");
    public static final By CART_COUNT_BADGE  = By.cssSelector(".cart-count");

    // ── USER ACCOUNT ──────────────────────────────────────────────────────────

    public static final By LOGIN_LINK    = By.linkText("Login");
    public static final By ACCOUNT_MENU  = By.cssSelector(".account-menu");

    // ── LOADING ───────────────────────────────────────────────────────────────

    // Loading spinner — wait for this to disappear before interacting
    public static final By LOADING_SPINNER = By.cssSelector(".loading-spinner");

    // ── DYNAMIC LOCATOR BUILDER ───────────────────────────────────────────────

    /**
     * Builds a locator dynamically for a nav category by name.
     *
     * WHY A METHOD INSTEAD OF A CONSTANT?
     * Category names change. If hardcoded, every name needs a constant.
     * A method takes the name as input and builds the XPath at runtime.
     *
     * Usage: By loc = HomePageLocators.categoryByName("Tableware");
     *        actions.hoverOver(loc);
     *
     * @param name  Exact category text as shown in the nav menu
     * @return      A By locator targeting that nav link
     */
    public static By categoryByName(String name) {
        return By.xpath("//nav//a[contains(text(),'" + name + "')]");
    }
}
