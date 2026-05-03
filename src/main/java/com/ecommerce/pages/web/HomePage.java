package com.ecommerce.pages.web;

import com.ecommerce.locators.web.HomePageLocators;
import com.ecommerce.utils.SeleniumActions;
import com.ecommerce.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;

/**
 * HomePage — Page Object for the website's Home Page.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  PAGE OBJECT MODEL (POM) RULES — memorize these!              │
 * │                                                               │
 * │  ✅ Page class = HOW to interact with the page                │
 * │  ✅ Locator class = WHAT element to interact with             │
 * │  ✅ Test class = WHAT to assert (pass/fail decisions)         │
 * │                                                               │
 * │  ❌ NO assertions (Assert.*) inside page classes              │
 * │  ❌ NO raw driver.findElement() — always use SeleniumActions  │
 * │  ❌ NO locators defined here — they live in HomePageLocators  │
 * └────────────────────────────────────────────────────────────────┘
 *
 * FLUENT PAGE OBJECT PATTERN:
 *   Methods that navigate to another page RETURN that page's object.
 *   This lets tests read like plain English:
 *
 *   CartPage cart = homePage.searchFor("plates")   // returns SearchPage
 *                           .clickFirstProduct()    // returns ProductPage
 *                           .addToCart();           // returns CartPage
 *
 *   No need to manually create page objects — the chain handles it!
 */
public class HomePage {

    private static final Logger log = LogManager.getLogger(HomePage.class);

    private final WebDriver       driver;
    private final SeleniumActions actions;   // All interactions go through here
    private final WaitUtils       waitUtils;

    /**
     * Constructor — every page object needs a driver.
     * Create in tests with: HomePage homePage = new HomePage(getWebDriver());
     */
    public HomePage(WebDriver driver) {
        this.driver    = driver;
        this.actions   = new SeleniumActions(driver);
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  PAGE ACTIONS — what you can DO on the Home Page
    // ══════════════════════════════════════════════════════════════

    /**
     * Types a search query and submits it.
     *
     * After searching, the browser navigates to the search results page.
     * We return a new SearchPage object — ready for the test to interact with.
     *
     * @param query  Search text (e.g., "dinner plates", "wine glasses")
     * @return       SearchPage — because we're now on that page
     */
    public SearchPage searchFor(String query) {
        log.info("🔍 Searching for: '{}'", query);

        // Type into the search input field
        actions.type(HomePageLocators.SEARCH_INPUT, query);

        // Submit by pressing Enter (more reliable than clicking search button)
        actions.pressEnter(HomePageLocators.SEARCH_INPUT);

        // Wait for URL to confirm navigation to search results
        // This prevents returning SearchPage before we've actually arrived
        waitUtils.waitForUrlContains("search");

        log.info("✅ Search submitted. Now on search results page.");

        // Return the NEXT page — caller is now on SearchPage
        return new SearchPage(driver);
    }

    /**
     * Clicks the cart icon to open the shopping cart.
     *
     * @return CartPage — because we navigate to the cart
     */
    public CartPage openCart() {
        log.info("🛒 Opening shopping cart...");
        actions.click(HomePageLocators.CART_ICON);
        return new CartPage(driver);
    }

    /**
     * Clicks the Login link to go to the login page.
     *
     * @return LoginPage — the next page we'll be on
     */
    public LoginPage goToLogin() {
        log.info("🔑 Navigating to login page...");
        actions.click(HomePageLocators.LOGIN_LINK);
        return new LoginPage(driver);
    }

    /**
     * Hovers over a navigation menu category to reveal its dropdown.
     *
     * Returns 'this' so you can chain actions:
     *   homePage.hoverOverCategory("Tableware").clickSubCategory("Plates")
     *
     * @param categoryName  Exact text of the nav category to hover
     * @return this         For method chaining
     */
    public HomePage hoverOverCategory(String categoryName) {
        log.info("🖱️ Hovering over category: '{}'", categoryName);
        // Uses the dynamic locator builder from HomePageLocators
        actions.hoverOver(HomePageLocators.categoryByName(categoryName));
        return this; // Return 'this' for chaining
    }

    /**
     * Waits for the page loading spinner to disappear.
     * Call this after actions that trigger page loading.
     *
     * @return this  For method chaining
     */
    public HomePage waitForPageToLoad() {
        waitUtils.waitForInvisible(HomePageLocators.LOADING_SPINNER);
        return this;
    }

    /**
     * Scrolls down to and clicks a category by its visible name.
     * Useful when categories are below the fold.
     *
     * @param categoryName  Category to click (e.g., "Dinnerware")
     */
    public void scrollAndClickCategory(String categoryName) {
        log.info("📜 Scrolling to and clicking category: '{}'", categoryName);
        actions.scrollAndClick(HomePageLocators.categoryByName(categoryName));
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS — return data for test assertions
    //
    //  These methods read state from the page.
    //  Tests call these and then assert on the returned values.
    //
    //  Example test:
    //    Assert.assertTrue(homePage.isLogoVisible(), "Logo should show");
    //    Assert.assertEquals(homePage.getCartCount(), "3", "Cart should have 3 items");
    // ══════════════════════════════════════════════════════════════

    /** @return true if the site logo is visible in the header */
    public boolean isLogoVisible() {
        return actions.isDisplayed(HomePageLocators.LOGO);
    }

    /**
     * @return number of category cards shown on the home page
     * Tests can assert: Assert.assertTrue(count >= 5, "...")
     */
    public int getCategoryCount() {
        return actions.getCount(HomePageLocators.CATEGORY_ITEMS);
    }

    /**
     * @return current cart item count shown on the badge (e.g., "3")
     * Tests can assert: Assert.assertEquals(homePage.getCartCount(), "3")
     */
    public String getCartCount() {
        return actions.getText(HomePageLocators.CART_COUNT_BADGE);
    }

    /** @return true if cart icon is shown in the header */
    public boolean isCartIconVisible() {
        return actions.isDisplayed(HomePageLocators.CART_ICON);
    }

    /** @return the <title> tag text of the current page */
    public String getPageTitle() {
        return actions.getPageTitle();
    }

    /** @return the current URL in the browser */
    public String getCurrentUrl() {
        return actions.getCurrentUrl();
    }
}
