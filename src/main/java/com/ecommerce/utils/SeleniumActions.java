package com.ecommerce.utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/**
 * SeleniumActions — reusable, abstracted web interaction methods.
 *
 * WHY THIS CLASS EXISTS:
 *   Instead of writing driver.findElement(By.id("x")).click() everywhere,
 *   page classes call: actions.click(By.id("x"))
 *
 *   This gives us:
 *   ✅ Consistent behavior — every click has retry + wait logic
 *   ✅ Single place to update if Selenium API changes
 *   ✅ Cleaner, more readable page object code
 *
 * All methods delegate to WaitUtils (for smart waits) and
 * ExceptionHandler (for stale element + click retry logic).
 */
public class SeleniumActions {

    private static final Logger log = LogManager.getLogger(SeleniumActions.class);

    private final WebDriver      driver;
    private final WaitUtils      waitUtils;
    private final ExceptionHandler exHandler;

    public SeleniumActions(WebDriver driver) {
        this.driver    = driver;
        this.waitUtils = new WaitUtils(driver);
        this.exHandler = new ExceptionHandler(driver);
    }


    // ══════════════════════════════════════════════════════════════
    //  BASIC INTERACTIONS
    // ══════════════════════════════════════════════════════════════

    /** Click an element (with retry for stale + intercepted click) */
    public void click(By locator) {
        exHandler.safeClick(locator);
    }

    /** Type text into an input field (clears existing text first) */
    public void type(By locator, String text) {
        exHandler.safeType(locator, text);
    }

    /** Get visible text of an element */
    public String getText(By locator) {
        return exHandler.safeGetText(locator);
    }

    /** Get value of an HTML attribute (href, class, data-*, value, etc.) */
    public String getAttribute(By locator, String attribute) {
        return exHandler.safeGetAttribute(locator, attribute);
    }

    /**
     * Check if element is visible RIGHT NOW (no waiting).
     * Returns false instead of throwing if element doesn't exist.
     *
     * USE FOR: soft assertions — "is the banner showing?"
     */
    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException e) {
            return false; // Element not in DOM = not displayed
        }
    }

    /**
     * Check if element is enabled (not grayed out).
     * USE FOR: asserting a button is/isn't active.
     */
    public boolean isEnabled(By locator) {
        try {
            return driver.findElement(locator).isEnabled();
        } catch (NoSuchElementException e) {
            return false;
        }
    }


    // ══════════════════════════════════════════════════════════════
    //  KEYBOARD ACTIONS
    // ══════════════════════════════════════════════════════════════

    /** Press Enter key on an element (submit search, confirm input) */
    public void pressEnter(By locator) {
        waitUtils.waitForClickable(locator).sendKeys(Keys.ENTER);
    }

    /** Press Tab key to move focus to the next field */
    public void pressTab(By locator) {
        waitUtils.waitForClickable(locator).sendKeys(Keys.TAB);
    }

    /** Press Escape key (close modals, cancel dialogs) */
    public void pressEscape() {
        driver.findElement(By.tagName("body")).sendKeys(Keys.ESCAPE);
    }

    /** Clear an input field */
    public void clear(By locator) {
        waitUtils.waitForVisible(locator).clear();
    }


    // ══════════════════════════════════════════════════════════════
    //  DROPDOWN (HTML <select> element)
    // ══════════════════════════════════════════════════════════════

    /**
     * Selects an option from a <select> dropdown by its visible text.
     *
     * IMPORTANT: This only works for native HTML <select> elements!
     * For custom dropdowns (React, MUI, etc.), use click() on the
     * dropdown trigger, then click() on the option.
     *
     * @param locator      The <select> element locator
     * @param visibleText  Text shown in the dropdown (e.g., "United States")
     */
    public void selectByText(By locator, String visibleText) {
        log.debug("📋 Selecting '{}' from: {}", visibleText, locator);
        Select select = new Select(waitUtils.waitForVisible(locator));
        select.selectByVisibleText(visibleText);
    }

    /** Select dropdown option by its value attribute */
    public void selectByValue(By locator, String value) {
        Select select = new Select(waitUtils.waitForVisible(locator));
        select.selectByValue(value);
    }

    /** Select dropdown option by its index (0-based) */
    public void selectByIndex(By locator, int index) {
        Select select = new Select(waitUtils.waitForVisible(locator));
        select.selectByIndex(index);
    }

    /** Get currently selected text from a dropdown */
    public String getSelectedText(By locator) {
        Select select = new Select(waitUtils.waitForVisible(locator));
        return select.getFirstSelectedOption().getText().trim();
    }


    // ══════════════════════════════════════════════════════════════
    //  MOUSE ACTIONS (hover, double-click, right-click)
    // ══════════════════════════════════════════════════════════════

    /**
     * Hover over an element (triggers CSS :hover styles and dropdowns).
     *
     * Uses Selenium's Actions class which sends real mouse move events.
     * USE FOR: Navigation mega-menus that appear on hover.
     */
    public void hoverOver(By locator) {
        log.debug("🖱️ Hovering over: {}", locator);
        WebElement element = waitUtils.waitForVisible(locator);
        new Actions(driver).moveToElement(element).perform();
    }

    /** Double-click an element */
    public void doubleClick(By locator) {
        WebElement element = waitUtils.waitForClickable(locator);
        new Actions(driver).doubleClick(element).perform();
    }

    /** Right-click an element (triggers context menu) */
    public void rightClick(By locator) {
        WebElement element = waitUtils.waitForVisible(locator);
        new Actions(driver).contextClick(element).perform();
    }

    /** Click and drag from source to target (drag-and-drop) */
    public void dragAndDrop(By source, By target) {
        WebElement from = waitUtils.waitForVisible(source);
        WebElement to   = waitUtils.waitForVisible(target);
        new Actions(driver).dragAndDrop(from, to).perform();
    }


    // ══════════════════════════════════════════════════════════════
    //  SCROLLING
    // ══════════════════════════════════════════════════════════════

    /** Scroll down by N pixels */
    public void scrollDown(int pixels) {
        ((JavascriptExecutor) driver)
            .executeScript("window.scrollBy(0, " + pixels + ");");
    }

    /** Scroll up by N pixels */
    public void scrollUp(int pixels) {
        ((JavascriptExecutor) driver)
            .executeScript("window.scrollBy(0, -" + pixels + ");");
    }

    /** Scroll to the very top of the page */
    public void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    /** Scroll to the very bottom of the page */
    public void scrollToBottom() {
        ((JavascriptExecutor) driver)
            .executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /** Scroll specific element into the center of the viewport, then click */
    public void scrollAndClick(By locator) {
        exHandler.scrollAndClick(locator);
    }


    // ══════════════════════════════════════════════════════════════
    //  MULTIPLE ELEMENTS
    // ══════════════════════════════════════════════════════════════

    /**
     * Returns ALL elements matching the locator as a List.
     * Returns an EMPTY LIST (never null) if no elements found.
     * Safe to iterate — no NullPointerException risk.
     */
    public List<WebElement> findAll(By locator) {
        return driver.findElements(locator); // Already returns empty list if none
    }

    /** Count how many elements match a locator on the current page */
    public int getCount(By locator) {
        return driver.findElements(locator).size();
    }


    // ══════════════════════════════════════════════════════════════
    //  NAVIGATION
    // ══════════════════════════════════════════════════════════════

    /** Navigate to a URL and wait for page to fully load */
    public void navigateTo(String url) {
        log.info("🔗 Navigating to: {}", url);
        driver.get(url);
        waitUtils.waitForPageLoad();
    }

    /** Browser back button */
    public void goBack() {
        driver.navigate().back();
        waitUtils.waitForPageLoad();
    }

    /** Browser forward button */
    public void goForward() {
        driver.navigate().forward();
        waitUtils.waitForPageLoad();
    }

    /** Refresh current page */
    public void refresh() {
        driver.navigate().refresh();
        waitUtils.waitForPageLoad();
    }

    /** Get the current page URL */
    public String getCurrentUrl() { return driver.getCurrentUrl(); }

    /** Get the current page title (<title> tag) */
    public String getPageTitle()  { return driver.getTitle(); }


    // ══════════════════════════════════════════════════════════════
    //  BROWSER WINDOWS / TABS
    // ══════════════════════════════════════════════════════════════

    /** Switch to the most recently opened browser window/tab */
    public void switchToNewWindow() {
        String newWindow = driver.getWindowHandles()
            .stream()
            .reduce((first, second) -> second) // Get last handle
            .orElseThrow(() -> new RuntimeException("No new window found"));
        driver.switchTo().window(newWindow);
    }

    /** Accept a browser alert dialog */
    public void acceptAlert() {
        waitUtils.waitForAlert().accept();
    }

    /** Dismiss (cancel) a browser alert dialog */
    public void dismissAlert() {
        waitUtils.waitForAlert().dismiss();
    }

    /** Get text shown in a browser alert dialog */
    public String getAlertText() {
        return waitUtils.waitForAlert().getText();
    }
}
