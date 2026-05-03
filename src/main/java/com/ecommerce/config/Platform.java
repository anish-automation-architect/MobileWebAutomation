package com.ecommerce.config;

/**
 * Platform enum defines all supported test platforms.
 *
 * WHY USE AN ENUM INSTEAD OF A STRING?
 *   Strings allow typos: "andriod", "WEB", "Ios" — all silently wrong.
 *   Enums are validated at COMPILE TIME. If you mistype Platform.ANDRIOD,
 *   the compiler catches it immediately before tests even run.
 *
 * HOW IT'S USED:
 *   1. testng.xml passes a string: <parameter name="platform" value="android"/>
 *   2. BaseTest converts it:  Platform.valueOf("ANDROID") → Platform.ANDROID
 *   3. DriverFactory switches on the enum to create the right driver.
 *
 * TO ADD A NEW PLATFORM (e.g., Windows desktop app):
 *   Just add: WINDOWS
 *   Then handle it in DriverFactory — one place to change.
 */
public enum Platform {

    WEB,         // Desktop browser: Chrome, Firefox, Edge
    ANDROID,     // Android native app via UiAutomator2 + Appium
    IOS,         // iOS native app via XCUITest + Appium
    MOBILE_WEB   // Mobile browser: Chrome on Android / Safari on iOS
}
