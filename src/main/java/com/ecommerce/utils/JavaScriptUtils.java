package com.ecommerce.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * JavaScriptUtils — executes JavaScript directly in the browser.
 *
 * WHEN TO USE JAVASCRIPT vs SELENIUM:
 *   Selenium: always try Selenium first (more readable, standard).
 *   JavaScript: use when Selenium fails because:
 *     - Element is not interactable (hidden, covered, disabled)
 *     - Need to read/set values Selenium can't access
 *     - Need to scroll to exact position
 *     - Need to manipulate DOM directly
 *     - Triggering events that Selenium's click doesn't fire
 *
 * HOW executeScript WORKS:
 *   driver.executeScript("return document.title;")
 *   → Runs JavaScript in the browser context
 *   → "arguments[0]" refers to the first WebElement passed as a parameter
 *   → "return" sends the value back to Java
 */
public class JavaScriptUtils {

    private static final Logger log = LogManager.getLogger(JavaScriptUtils.class);

    private final WebDriver          driver;
    private final JavascriptExecutor js;

    public JavaScriptUtils(WebDriver driver) {
        this.driver = driver;
        // Cast driver to JavascriptExecutor — works for ChromeDriver, FirefoxDriver, etc.
        this.js = (JavascriptExecutor) driver;
    }


    // ══════════════════════════════════════════════════════════════
    //  CLICK
    // ══════════════════════════════════════════════════════════════

    /**
     * Clicks an element via JavaScript — bypasses overlapping elements.
     *
     * USE WHEN:
     *   - Normal click throws ElementClickInterceptedException
     *   - Element is behind a transparent overlay
     *   - Cookie banner / chat widget is blocking the element
     *
     * "arguments[0]" = the WebElement passed as second parameter.
     */
    public void jsClick(By locator) {
        WebElement el = driver.findElement(locator);
        js.executeScript("arguments[0].click();", el);
        log.debug("✅ JS click on: {}", locator);
    }

    public void jsClick(WebElement element) {
        js.executeScript("arguments[0].click();", element);
    }


    // ══════════════════════════════════════════════════════════════
    //  SCROLL
    // ══════════════════════════════════════════════════════════════

    /**
     * Scrolls an element into the center of the visible viewport.
     *
     * scrollIntoView({block: 'center'}) = centers element vertically.
     * Better than scrollIntoView(true) which may hide behind sticky headers.
     */
    public void scrollIntoView(By locator) {
        WebElement el = driver.findElement(locator);
        js.executeScript(
            "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", el
        );
    }

    public void scrollIntoView(WebElement element) {
        js.executeScript(
            "arguments[0].scrollIntoView({block: 'center', behavior: 'smooth'});", element
        );
    }

    /** Scroll to exact pixel coordinates on the page */
    public void scrollTo(int x, int y) {
        js.executeScript("window.scrollTo(" + x + ", " + y + ");");
    }

    /** Scroll down by N pixels from current position */
    public void scrollByY(int pixels) {
        js.executeScript("window.scrollBy(0, " + pixels + ");");
    }


    // ══════════════════════════════════════════════════════════════
    //  READ / WRITE VALUES
    // ══════════════════════════════════════════════════════════════

    /**
     * Gets the "value" property of an input element.
     *
     * WHY: el.getAttribute("value") sometimes lags behind user typing.
     * JavaScript reads the live DOM property directly.
     */
    public String getValue(By locator) {
        WebElement el = driver.findElement(locator);
        Object result = js.executeScript("return arguments[0].value;", el);
        return result != null ? result.toString() : "";
    }

    /**
     * Sets the value of an input field directly via JavaScript.
     *
     * USE WHEN:
     *   - sendKeys() is blocked (read-only attribute in HTML but editable via JS)
     *   - Date picker inputs that don't accept sendKeys
     *   - Hidden inputs that need a value set
     */
    public void setValue(By locator, String value) {
        WebElement el = driver.findElement(locator);
        js.executeScript("arguments[0].value = '" + value + "';", el);
        log.debug("✅ JS setValue '{}' on: {}", value, locator);
    }

    /** Gets an element's attribute via JavaScript (more reliable than Selenium) */
    public String getAttribute(By locator, String attribute) {
        WebElement el = driver.findElement(locator);
        Object result = js.executeScript(
            "return arguments[0].getAttribute('" + attribute + "');", el
        );
        return result != null ? result.toString() : "";
    }


    // ══════════════════════════════════════════════════════════════
    //  PAGE INFO
    // ══════════════════════════════════════════════════════════════

    /** Gets the current page title via JavaScript */
    public String getTitle() {
        return (String) js.executeScript("return document.title;");
    }

    /** Gets the current URL via JavaScript */
    public String getUrl() {
        return (String) js.executeScript("return window.location.href;");
    }

    /**
     * Checks if the page has fully loaded.
     * document.readyState == "complete" means all resources are loaded.
     */
    public boolean isPageLoaded() {
        return "complete".equals(js.executeScript("return document.readyState;"));
    }

    /**
     * Highlights an element with a red border — useful during debugging.
     * Helps visualize which element Selenium found.
     *
     * Call this before an action and you'll see the element highlighted.
     */
    public void highlightElement(By locator) {
        WebElement el = driver.findElement(locator);
        js.executeScript(
            "arguments[0].style.border='3px solid red'; " +
            "arguments[0].style.backgroundColor='yellow';", el
        );
    }

    /**
     * Executes any arbitrary JavaScript and returns the result.
     * Use for one-off JS commands not covered by other methods.
     *
     * @param script  JavaScript to execute
     * @return        Result (cast to appropriate type)
     */
    public Object execute(String script) {
        return js.executeScript(script);
    }

    /** Executes JavaScript with WebElement arguments */
    public Object execute(String script, WebElement element) {
        return js.executeScript(script, element);
    }
}
