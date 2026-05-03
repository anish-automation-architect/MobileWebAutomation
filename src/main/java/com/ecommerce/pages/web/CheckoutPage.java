package com.ecommerce.pages.web;

import com.ecommerce.utils.SeleniumActions;
import com.ecommerce.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * CheckoutPage — Page Object for the Checkout page.
 *
 * Returned by: CartPage.proceedToCheckout()
 */
public class CheckoutPage {

    private static final Logger log = LogManager.getLogger(CheckoutPage.class);

    private static final By FIRST_NAME    = By.cssSelector("input[name='firstName']");
    private static final By LAST_NAME     = By.cssSelector("input[name='lastName']");
    private static final By ADDRESS       = By.cssSelector("input[name='address']");
    private static final By CITY          = By.cssSelector("input[name='city']");
    private static final By ZIP_CODE      = By.cssSelector("input[name='zipCode']");
    private static final By COUNTRY       = By.cssSelector("select[name='country']");
    private static final By PLACE_ORDER   = By.cssSelector("[data-testid='place-order-btn']");
    private static final By ORDER_CONFIRM = By.cssSelector(".order-confirmation");
    private static final By ORDER_NUMBER  = By.cssSelector(".order-number");

    private final WebDriver       driver;
    private final SeleniumActions actions;
    private final WaitUtils       waitUtils;

    public CheckoutPage(WebDriver driver) {
        this.driver    = driver;
        this.actions   = new SeleniumActions(driver);
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Fills in all shipping address fields.
     *
     * @return this  For chaining: page.fillAddress(...).placeOrder()
     */
    public CheckoutPage fillShippingAddress(String firstName, String lastName,
                                             String address, String city,
                                             String zip, String country) {
        log.info("📦 Filling shipping address for: {} {}", firstName, lastName);
        actions.type(FIRST_NAME, firstName);
        actions.type(LAST_NAME,  lastName);
        actions.type(ADDRESS,    address);
        actions.type(CITY,       city);
        actions.type(ZIP_CODE,   zip);
        actions.selectByText(COUNTRY, country);
        return this;
    }

    /**
     * Clicks Place Order button.
     * Waits for order confirmation to appear.
     *
     * @return this  (now showing order confirmation — call getOrderNumber())
     */
    public CheckoutPage placeOrder() {
        log.info("🎉 Placing order...");
        actions.click(PLACE_ORDER);
        waitUtils.waitForVisible(ORDER_CONFIRM);
        log.info("✅ Order placed successfully.");
        return this;
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /** @return true if the order confirmation section is displayed */
    public boolean isOrderConfirmed() {
        return actions.isDisplayed(ORDER_CONFIRM);
    }

    /** @return the order number string shown on confirmation (e.g., "#RW-12345") */
    public String getOrderNumber() {
        return actions.getText(ORDER_NUMBER);
    }

    /** @return true if the Place Order button is visible */
    public boolean isOnCheckoutPage() {
        return actions.isDisplayed(PLACE_ORDER);
    }
}
