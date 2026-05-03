package com.ecommerce.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;

/**
 * ExceptionHandler — wraps risky Selenium operations with retry logic.
 *
 * ┌────────────────────────────────────────────────────────────────────┐
 * │  THE 3 MOST COMMON SELENIUM EXCEPTIONS AND HOW WE FIX THEM        │
 * │                                                                    │
 * │  1. StaleElementReferenceException                                 │
 * │     WHAT: Page re-rendered — your WebElement reference is dead.   │
 * │     FIX:  Re-find the element and retry the action.               │
 * │                                                                    │
 * │  2. ElementClickInterceptedException                               │
 * │     WHAT: Another element (cookie banner, popup) covers the       │
 * │           element you want to click.                               │
 * │     FIX:  Fall back to JavascriptExecutor.click() which bypasses  │
 * │           overlapping elements completely.                         │
 * │                                                                    │
 * │  3. ElementNotInteractableException                                │
 * │     WHAT: Element is hidden, off-screen, or disabled.             │
 * │     FIX:  Scroll element into view first, then click.             │
 * └────────────────────────────────────────────────────────────────────┘
 *
 * KEY DESIGN RULE:
 *   NEVER store a WebElement variable and retry with the same reference!
 *   The whole point of retry is to get a FRESH reference on each attempt.
 *   ❌ WRONG:  WebElement el = driver.findElement(loc);
 *              for (retry) { el.click(); }       ← same stale el!
 *   ✅ RIGHT:  for (retry) { driver.findElement(loc).click(); }
 */
public class ExceptionHandler {

    private static final Logger log = LogManager.getLogger(ExceptionHandler.class);

    private final WebDriver driver;
    private final WaitUtils waitUtils;

    // How many times to retry before giving up
    private static final int MAX_RETRIES = 3;

    // How long to wait between retries (milliseconds)
    private static final int RETRY_PAUSE_MS = 500;

    public ExceptionHandler(WebDriver driver) {
        this.driver    = driver;
        this.waitUtils = new WaitUtils(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  SAFE CLICK — with retry for stale + intercepted
    // ══════════════════════════════════════════════════════════════

    /**
     * Clicks an element with automatic retry for common exceptions.
     *
     * FLOW:
     *   Attempt 1: wait for clickable → click
     *   If StaleElement: pause 500ms → Attempt 2: wait for clickable → click
     *   If Intercepted:  try JavaScript click (bypasses overlay)
     *   After MAX_RETRIES failures: throw with clear message
     *
     * @param locator  The By locator of the element to click
     */
    public void safeClick(By locator) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                log.debug("🖱️ Click attempt {} on: {}", attempt, locator);

                // waitForClickable re-finds element each call — always fresh!
                waitUtils.waitForClickable(locator).click();

                log.debug("✅ Click successful.");
                return; // Exit on success

            } catch (StaleElementReferenceException e) {
                log.warn("⚠️ Stale element on click (attempt {}). Retrying...", attempt);
                if (attempt == MAX_RETRIES) {
                    throw new RuntimeException(
                        "❌ Element still stale after " + MAX_RETRIES + " retries: " + locator, e
                    );
                }
                pause(RETRY_PAUSE_MS); // Brief pause to let DOM settle

            } catch (ElementClickInterceptedException e) {
                // Something is covering our element — use JavaScript click
                log.warn("⚠️ Click intercepted on attempt {}. Trying JS click...", attempt);
                try {
                    WebElement el = driver.findElement(locator); // Fresh find!
                    ((JavascriptExecutor) driver)
                        .executeScript("arguments[0].click();", el);
                    log.debug("✅ JS click successful.");
                    return;
                } catch (Exception jsException) {
                    if (attempt == MAX_RETRIES) {
                        throw new RuntimeException(
                            "❌ Both normal and JS click failed: " + locator, jsException
                        );
                    }
                }
            }
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  SAFE TYPE — clear + type with retry
    // ══════════════════════════════════════════════════════════════

    /**
     * Types text into an input field with retry for stale element.
     *
     * WHY clear() first?
     *   Without clear(), if the field already has "old text",
     *   sendKeys("new") produces "old textnew" — a test bug!
     *
     * @param locator  The input field locator
     * @param text     Text to enter
     */
    public void safeType(By locator, String text) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                log.debug("⌨️ Typing '{}' (attempt {}): {}", text, attempt, locator);

                WebElement el = waitUtils.waitForVisible(locator);
                el.clear();       // Remove existing content first
                el.sendKeys(text); // Type new content

                log.debug("✅ Type successful.");
                return;

            } catch (StaleElementReferenceException e) {
                log.warn("⚠️ Stale element while typing (attempt {}). Retrying...", attempt);
                if (attempt == MAX_RETRIES) {
                    throw new RuntimeException(
                        "❌ Cannot type after " + MAX_RETRIES + " retries: " + locator, e
                    );
                }
                pause(RETRY_PAUSE_MS);
            }
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  SAFE GET TEXT — with retry
    // ══════════════════════════════════════════════════════════════

    /**
     * Gets visible text of an element safely.
     *
     * Returns empty string "" on persistent failure — never null.
     * This prevents NullPointerException in assertions.
     *
     * @param locator  The element locator
     * @return The element's trimmed text, or "" on failure
     */
    public String safeGetText(By locator) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                String text = waitUtils.waitForVisible(locator).getText().trim();
                log.debug("📖 Got text: '{}'", text);
                return text;
            } catch (StaleElementReferenceException e) {
                log.warn("⚠️ Stale element getting text (attempt {}). Retrying...", attempt);
                if (attempt == MAX_RETRIES) return "";
                pause(RETRY_PAUSE_MS);
            }
        }
        return "";
    }


    // ══════════════════════════════════════════════════════════════
    //  SCROLL + CLICK — for off-screen elements
    // ══════════════════════════════════════════════════════════════

    /**
     * Scrolls element into the center of the viewport, then clicks it.
     *
     * USE WHEN: Element is below the fold (user would need to scroll to see it).
     * scrollIntoView({block: 'center'}) scrolls just enough to center the element.
     * The small pause allows the scroll animation to complete.
     *
     * @param locator  The element to scroll to and click
     */
    public void scrollAndClick(By locator) {
        log.debug("📜 Scrolling to element: {}", locator);

        // fluentWait handles stale element during the find
        WebElement el = waitUtils.fluentWait(locator);

        // JavaScript scroll — works even with sticky headers/footers
        ((JavascriptExecutor) driver).executeScript(
            "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", el
        );

        pause(400); // Wait for scroll animation
        el.click();
        log.debug("✅ Scroll + click successful.");
    }


    // ══════════════════════════════════════════════════════════════
    //  SAFE GET ATTRIBUTE
    // ══════════════════════════════════════════════════════════════

    /**
     * Gets an HTML attribute value safely (e.g., "href", "class", "value").
     *
     * @param locator    The element locator
     * @param attribute  Attribute name (e.g., "href", "data-id", "class")
     * @return The attribute value, or "" on failure
     */
    public String safeGetAttribute(By locator, String attribute) {
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                String value = waitUtils.waitForVisible(locator)
                                       .getAttribute(attribute);
                return value != null ? value.trim() : "";
            } catch (StaleElementReferenceException e) {
                if (attempt == MAX_RETRIES) return "";
                pause(RETRY_PAUSE_MS);
            }
        }
        return "";
    }


    // ══════════════════════════════════════════════════════════════
    //  PRIVATE HELPER
    // ══════════════════════════════════════════════════════════════

    /**
     * Pauses execution for the given milliseconds.
     * Only used BETWEEN retries — never for general waits!
     */
    private void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // Restore interrupt flag
        }
    }
}
