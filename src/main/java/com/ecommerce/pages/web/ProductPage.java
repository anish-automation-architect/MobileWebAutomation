package com.ecommerce.pages.web;

import com.ecommerce.utils.SeleniumActions;
import com.ecommerce.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * ProductPage — Page Object for the Product Detail page.
 *
 * Returned by: SearchPage.clickFirstProduct() or SearchPage.clickProduct(title)
 * Navigates to: CartPage (after addToCart())
 */
public class ProductPage {

    private static final Logger log = LogManager.getLogger(ProductPage.class);

    private static final By PRODUCT_TITLE    = By.cssSelector("h1.product-title");
    private static final By PRODUCT_PRICE    = By.cssSelector(".product-price .current-price");
    private static final By QUANTITY_INPUT   = By.cssSelector("input.quantity-selector");
    private static final By ADD_TO_CART_BTN  = By.cssSelector("[data-testid='add-to-cart']");
    private static final By SUCCESS_TOAST    = By.cssSelector(".add-to-cart-success");
    private static final By PRODUCT_IMAGE    = By.cssSelector(".product-image-main img");
    private static final By PRODUCT_DESC     = By.cssSelector(".product-description");
    private static final By IN_STOCK_LABEL   = By.cssSelector(".stock-status.in-stock");
    private static final By OUT_OF_STOCK_MSG = By.cssSelector(".stock-status.out-of-stock");

    private final WebDriver       driver;
    private final SeleniumActions actions;
    private final WaitUtils       waitUtils;

    public ProductPage(WebDriver driver) {
        this.driver    = driver;
        this.actions   = new SeleniumActions(driver);
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Sets the quantity and adds the product to cart.
     *
     * Waits for the success toast notification to confirm the item was added,
     * then returns CartPage so the test can continue in the cart.
     *
     * @param quantity  Number of items to add (e.g., 2)
     * @return CartPage
     */
    public CartPage addToCart(int quantity) {
        log.info("🛒 Adding {} of '{}' to cart...", quantity, getProductTitle());

        // Set quantity
        actions.clear(QUANTITY_INPUT);
        actions.type(QUANTITY_INPUT, String.valueOf(quantity));

        // Click Add to Cart
        actions.click(ADD_TO_CART_BTN);

        // Wait for the success notification to confirm action completed
        waitUtils.waitForVisible(SUCCESS_TOAST);

        log.info("✅ Product added to cart.");
        return new CartPage(driver);
    }

    /**
     * Adds 1 item to cart (default quantity).
     *
     * @return CartPage
     */
    public CartPage addToCart() {
        return addToCart(1);
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /** @return the product's H1 title text */
    public String getProductTitle() {
        return actions.getText(PRODUCT_TITLE);
    }

    /** @return the product price as shown (e.g., "$12.99") */
    public String getProductPrice() {
        return actions.getText(PRODUCT_PRICE);
    }

    /** @return true if the product is marked as In Stock */
    public boolean isInStock() {
        return actions.isDisplayed(IN_STOCK_LABEL);
    }

    /** @return true if the product is marked as Out of Stock */
    public boolean isOutOfStock() {
        return actions.isDisplayed(OUT_OF_STOCK_MSG);
    }

    /** @return true if Add to Cart button is visible and enabled */
    public boolean isAddToCartEnabled() {
        return actions.isEnabled(ADD_TO_CART_BTN);
    }

    /** @return the product description text */
    public String getDescription() {
        return actions.getText(PRODUCT_DESC);
    }

    /** @return true if the main product image is visible */
    public boolean isImageDisplayed() {
        return actions.isDisplayed(PRODUCT_IMAGE);
    }
}
