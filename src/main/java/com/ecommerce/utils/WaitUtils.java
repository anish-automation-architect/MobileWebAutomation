package com.ecommerce.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * WaitUtils — smart waiting strategies to eliminate test flakiness.
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  THE 3 TYPES OF WAITS — when to use each                        │
 * │                                                                 │
 * │  1. IMPLICIT WAIT (set in DriverFactory — applies globally)     │
 * │     "Wait up to N seconds for ANY findElement() call."          │
 * │     Simple but dumb — same timeout for everything.              │
 * │                                                                 │
 * │  2. EXPLICIT WAIT (WebDriverWait + ExpectedConditions)          │
 * │     "Wait until THIS specific condition is true."               │
 * │     Smart — each wait is tailored to its element. PREFERRED!    │
 * │                                                                 │
 * │  3. FLUENT WAIT (most powerful — use for dynamic elements)      │
 * │     "Check every N ms, ignore specific exceptions until ready." │
 * │     Best for: React/Vue/Angular pages that re-render often.     │
 * └─────────────────────────────────────────────────────────────────┘
 *
 * ❌ NEVER use Thread.sleep(3000) — it always waits the full time
 *    even if the element appears in 200ms. Slows your suite massively.
 * ✅ ALWAYS use WaitUtils — moves on as soon as the condition is met.
 */
public class WaitUtils {

    private static final Logger log = LogManager.getLogger(WaitUtils.class);

    private static final int DEFAULT_TIMEOUT = 10;    // seconds
    private static final int DEFAULT_POLL_MS  = 500;  // milliseconds

    private final WebDriver driver;
    private final WebDriverWait wait;

    /**
     * Default constructor — uses 10 second timeout.
     * Use this for most cases.
     */
    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT));
    }

    /**
     * Custom timeout constructor.
     * Use when you know an element takes longer (e.g. slow network pages).
     * Example: new WaitUtils(driver, 30) for a heavy checkout page.
     */
    public WaitUtils(WebDriver driver, int timeoutSeconds) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
    }


    // ══════════════════════════════════════════════════════════════
    //  EXPLICIT WAITS — for specific conditions
    // ══════════════════════════════════════════════════════════════

    /**
     * Waits until element is VISIBLE (in DOM AND not hidden by CSS).
     *
     * USE WHEN: Element is loaded by JavaScript after page load.
     * Example: waitForVisible(searchResultsLocator) after clicking Search.
     *
     * @param locator  The By locator of the element
     * @return WebElement once it's visible (ready to read text from)
     */
    public WebElement waitForVisible(By locator) {
        log.debug("⏳ Waiting for visible: {}", locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits until element is CLICKABLE (visible AND enabled).
     *
     * USE WHEN: Waiting to click a button that might be:
     *   - Disabled until a form is filled in
     *   - Covered by a loading overlay
     *   - Not yet rendered
     *
     * @param locator  The By locator of the element
     * @return WebElement once it's ready to be clicked
     */
    public WebElement waitForClickable(By locator) {
        log.debug("⏳ Waiting for clickable: {}", locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits until element DISAPPEARS from the screen.
     *
     * USE WHEN: Waiting for a loading spinner or modal to close
     * before interacting with the page underneath it.
     *
     * Example:
     *   waitUtils.waitForInvisible(LOADING_SPINNER);  // Wait for spinner
     *   actions.click(ADD_TO_CART_BUTTON);            // Then click
     *
     * @return true when element is gone
     */
    public boolean waitForInvisible(By locator) {
        log.debug("⏳ Waiting for invisible: {}", locator);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits until the current URL contains a specific text fragment.
     *
     * USE WHEN: Confirming navigation happened after clicking a link.
     * Example: After clicking "Cart", wait until URL contains "/cart"
     *
     * @param urlFragment  Partial URL text to look for
     * @return true when URL contains the fragment
     */
    public boolean waitForUrlContains(String urlFragment) {
        log.debug("⏳ Waiting for URL to contain: {}", urlFragment);
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits until an element's text matches exactly.
     *
     * USE WHEN: Waiting for a price, count, or status to update.
     * Example: waitForTextToBe(CART_BADGE, "3") after adding 3 items.
     */
    public boolean waitForTextToBe(By locator, String expectedText) {
        log.debug("⏳ Waiting for text '{}' in: {}", expectedText, locator);
        return wait.until(ExpectedConditions.textToBe(locator, expectedText));
    }

    /**
     * Waits for an alert/confirm dialog to appear.
     * USE WHEN: Testing browser native alert boxes.
     */
    public Alert waitForAlert() {
        log.debug("⏳ Waiting for browser alert...");
        return wait.until(ExpectedConditions.alertIsPresent());
    }


    // ══════════════════════════════════════════════════════════════
    //  FLUENT WAIT — most powerful, for dynamic elements
    // ══════════════════════════════════════════════════════════════

    /**
     * FluentWait: polls every 500ms, IGNORES StaleElementReferenceException.
     *
     * ┌──────────────────────────────────────────────────────────┐
     * │  WHAT IS STALE ELEMENT?                                  │
     * │                                                          │
     * │  Modern apps (React, Vue) re-render the DOM when data    │
     * │  changes. Your old WebElement reference points to a node  │
     * │  that no longer exists in DOM → StaleElementException!   │
     * │                                                          │
     * │  FluentWait RE-FINDS the element on each polling cycle.  │
     * │  If it's stale, it just finds a fresh one. Solved!       │
     * └──────────────────────────────────────────────────────────┘
     *
     * WHEN TO USE fluentWait over waitForVisible:
     *   - Element appears, disappears, then reappears (animations)
     *   - StaleElementReferenceException keeps happening
     *   - Element loads from an API call (AJAX)
     *   - Search suggestions appearing as you type
     *
     * @param locator  The By locator of the element
     * @return WebElement once it's found and stable
     */
    public WebElement fluentWait(By locator) {
        log.debug("⏳ Fluent waiting for: {}", locator);

        return new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(DEFAULT_TIMEOUT))
            .pollingEvery(Duration.ofMillis(DEFAULT_POLL_MS))
            // IGNORING means: if this exception is thrown during polling,
            // don't fail — just try again on the next poll cycle
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class) // ← KEY for dynamic pages
            .withMessage("Element not found after " + DEFAULT_TIMEOUT + "s: " + locator)
            // Lambda runs on each polling cycle until it returns non-null
            .until(d -> d.findElement(locator));
    }

    /**
     * FluentWait with custom timeout and polling interval.
     *
     * @param locator      The element to find
     * @param timeoutSec   Max seconds to wait
     * @param pollMs       How often to retry (milliseconds)
     */
    public WebElement fluentWait(By locator, int timeoutSec, int pollMs) {
        return new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(timeoutSec))
            .pollingEvery(Duration.ofMillis(pollMs))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class)
            .until(d -> d.findElement(locator));
    }

    /**
     * Waits for the page to fully load.
     * Uses JavaScript's document.readyState which equals "complete"
     * only after all resources (images, scripts) have loaded.
     *
     * USE AFTER: driver.get(url) or clicking links that navigate.
     */
    public void waitForPageLoad() {
        log.debug("⏳ Waiting for full page load...");
        wait.until(d ->
            ((JavascriptExecutor) d)
                .executeScript("return document.readyState")
                .equals("complete")
        );
        log.debug("✅ Page fully loaded.");
    }
}
