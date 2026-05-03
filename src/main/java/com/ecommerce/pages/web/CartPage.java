package com.ecommerce.pages.web;

import com.ecommerce.utils.SeleniumActions;
import com.ecommerce.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * CartPage — Page Object for the Shopping Cart page.
 *
 * Returned by: HomePage.openCart() / ProductPage.addToCart()
 * Navigates to: CheckoutPage (when Checkout button clicked)
 */
public class CartPage {

    private static final Logger log = LogManager.getLogger(CartPage.class);

    private final WebDriver       driver;
    private final SeleniumActions actions;
    private final WaitUtils       waitUtils;

    // ── LOCATORS (defined inline for brevity — move to CartPageLocators.java) ──
    private static final By CART_CONTAINER   = By.cssSelector(".cart-container");  // page root
    private static final By CART_ITEMS       = By.cssSelector(".cart-item");
    private static final By CART_TOTAL       = By.cssSelector("[data-testid='cart-total']");
    private static final By CHECKOUT_BUTTON  = By.cssSelector("[data-testid='checkout-btn']");
    private static final By EMPTY_CART_MSG   = By.cssSelector(".empty-cart-message");
    private static final By REMOVE_ITEM_BTN  = By.cssSelector(".cart-item .remove-btn");
    private static final By QUANTITY_INPUT   = By.cssSelector(".cart-item .quantity-input");

    public CartPage(WebDriver driver) {
        this.driver    = driver;
        this.actions   = new SeleniumActions(driver);
        this.waitUtils = new WaitUtils(driver);
    }

    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Clicks the Checkout button to proceed to checkout.
     * @return CheckoutPage — we navigate there
     */
    public CheckoutPage proceedToCheckout() {
        log.info("💳 Proceeding to checkout...");
        actions.click(CHECKOUT_BUTTON);
        waitUtils.waitForUrlContains("checkout");
        return new CheckoutPage(driver);
    }

    /**
     * Removes the first item from the cart.
     * @return this — stays on CartPage
     */
    public CartPage removeFirstItem() {
        log.info("🗑️ Removing first cart item...");
        actions.click(REMOVE_ITEM_BTN);
        return this;
    }

    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /**
     * @return true if the Cart page has fully loaded.
     *
     * WHY THIS METHOD EXISTS:
     *   Tests call this immediately after navigation to confirm the cart
     *   page actually loaded before making further assertions.
     *   Without this check, assertions on getItemCount() etc. could run
     *   before the page is ready — producing false failures.
     *
     *   Usage:
     *     CartPage cart = homePage.openCart();
     *     Assert.assertTrue(cart.isLoaded(), "Cart page should load");
     */
    public boolean isLoaded() {
        return actions.isDisplayed(CART_CONTAINER);
    }

    /** @return number of distinct items in the cart */
    public int getItemCount() {
        return actions.getCount(CART_ITEMS);
    }

    /** @return total price string shown at cart bottom (e.g., "$49.99") */
    public String getCartTotal() {
        return actions.getText(CART_TOTAL);
    }

    /** @return true if cart is empty */
    public boolean isCartEmpty() {
        return actions.isDisplayed(EMPTY_CART_MSG);
    }

    /** @return true if Checkout button is clickable */
    public boolean isCheckoutEnabled() {
        return actions.isEnabled(CHECKOUT_BUTTON);
    }
}
