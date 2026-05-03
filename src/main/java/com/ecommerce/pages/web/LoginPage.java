package com.ecommerce.pages.web;

import com.ecommerce.utils.SeleniumActions;
import com.ecommerce.utils.WaitUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * LoginPage — Page Object for the Login / Sign-In page.
 *
 * Returned by: HomePage.goToLogin()
 * Navigates to: HomePage (on successful login)
 */
public class LoginPage {

    private static final Logger log = LogManager.getLogger(LoginPage.class);

    private static final By EMAIL_INPUT    = By.cssSelector("input[type='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("input[type='password']");
    private static final By LOGIN_BUTTON   = By.cssSelector("button[type='submit']");
    private static final By ERROR_MESSAGE  = By.cssSelector(".login-error");
    private static final By SUCCESS_BANNER = By.cssSelector(".login-success");

    private final WebDriver       driver;
    private final SeleniumActions actions;
    private final WaitUtils       waitUtils;

    public LoginPage(WebDriver driver) {
        this.driver    = driver;
        this.actions   = new SeleniumActions(driver);
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  ACTIONS
    // ══════════════════════════════════════════════════════════════

    /**
     * Fills in email and password, then clicks the login button.
     *
     * On success: redirects to Home — we return HomePage.
     * On failure: stays on Login page — test can check getErrorMessage().
     *
     * @param email     User's email address
     * @param password  User's password
     * @return HomePage  (call only if you expect successful login)
     */
    public HomePage loginWith(String email, String password) {
        log.info("🔑 Logging in as: {}", email);
        actions.type(EMAIL_INPUT, email);
        actions.type(PASSWORD_INPUT, password);
        actions.click(LOGIN_BUTTON);
        waitUtils.waitForUrlContains("/account"); // Wait for redirect
        return new HomePage(driver);
    }

    /**
     * Attempts login and stays on the login page.
     * Use when testing invalid credentials — page stays here.
     *
     * @param email     Invalid email
     * @param password  Invalid password
     * @return this     (still on login page — call getErrorMessage())
     */
    public LoginPage attemptLoginWith(String email, String password) {
        log.info("🔑 Attempting login (expecting failure) as: {}", email);
        actions.type(EMAIL_INPUT, email);
        actions.type(PASSWORD_INPUT, password);
        actions.click(LOGIN_BUTTON);
        // Wait for error message to appear (not a redirect)
        waitUtils.waitForVisible(ERROR_MESSAGE);
        return this;
    }


    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION HELPERS
    // ══════════════════════════════════════════════════════════════

    /** @return the error message text shown after a failed login */
    public String getErrorMessage() {
        return actions.getText(ERROR_MESSAGE);
    }

    /** @return true if error message is displayed */
    public boolean isErrorDisplayed() {
        return actions.isDisplayed(ERROR_MESSAGE);
    }

    /** @return true if login button is present on this page */
    public boolean isOnLoginPage() {
        return actions.isDisplayed(LOGIN_BUTTON);
    }
}
