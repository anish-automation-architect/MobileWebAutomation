# E-Commerce Automation Framework
### Java · Selenium 4 · Appium 2 · TestNG · POM

> Covers **Web** (Chrome/Firefox/Edge) + **Android Native** + **iOS Native** + **Mobile Web** from a single unified codebase.

---

## 📁 Project Structure

```
ecommerce-automation/
├── src/main/java/com/ecommerce/
│   ├── base/
│   │   └── BaseTest.java                  ← Parent of ALL tests (driver setup/teardown)
│   ├── config/
│   │   ├── Platform.java                  ← Enum: WEB | ANDROID | IOS | MOBILE_WEB
│   │   ├── ConfigReader.java              ← Reads config.properties
│   │   └── DriverFactory.java             ← Creates Web/Android/iOS/MobileWeb drivers
│   ├── locators/
│   │   ├── web/
│   │   │   ├── HomePageLocators.java
│   │   │   └── SearchPageLocators.java
│   │   └── mobile/
│   │       ├── android/
│   │       │   └── AndroidHomeLocators.java
│   │       └── ios/
│   │           └── IOSHomeLocators.java
│   ├── pages/
│   │   ├── web/
│   │   │   ├── HomePage.java
│   │   │   ├── SearchPage.java
│   │   │   ├── ProductPage.java
│   │   │   ├── CartPage.java
│   │   │   ├── LoginPage.java
│   │   │   └── CheckoutPage.java
│   │   └── mobile/
│   │       ├── android/
│   │       │   ├── AndroidHomePage.java
│   │       │   ├── AndroidSearchResultPage.java
│   │       │   ├── AndroidProductPage.java
│   │       │   └── AndroidCartPage.java
│   │       └── ios/
│   │           ├── IOSHomePage.java
│   │           ├── IOSSearchResultPage.java
│   │           ├── IOSProductPage.java
│   │           ├── IOSCartPage.java
│   │           └── IOSAccountPage.java
│   ├── utils/
│   │   ├── WaitUtils.java                 ← Explicit + Fluent waits (anti-flakiness)
│   │   ├── ExceptionHandler.java          ← Stale element retry + JS click fallback
│   │   ├── SeleniumActions.java           ← Web interaction wrappers
│   │   ├── AppiumActions.java             ← Mobile gestures (W3C API)
│   │   ├── JavaScriptUtils.java           ← JS executor helpers
│   │   ├── ScreenshotUtils.java           ← Captures PNG on test failure
│   │   └── RetryAnalyzer.java             ← Auto-retry flaky tests
│   ├── listeners/
│   │   └── TestListeners.java             ← TestNG lifecycle hooks → ExtentReport
│   └── reports/
│       └── ExtentReportManager.java       ← HTML report setup (Singleton)
│
├── src/test/java/com/ecommerce/tests/
│   ├── web/
│   │   ├── HomePageTests.java
│   │   └── SearchPageTests.java
│   └── mobile/
│       ├── AndroidHomeTests.java
│       ├── IOSHomeTests.java
│       └── MobileWebHomeTests.java
│
├── src/test/resources/
│   ├── config.properties                  ← All env settings (browser, device, URL)
│   ├── testng.xml                         ← Suite, parallel config, platform params
│   └── log4j2.xml                         ← Console + file logging config
│
├── screenshots/                           ← Auto-created: failure screenshots
├── reports/                               ← Auto-created: HTML ExtentReports
├── logs/                                  ← Auto-created: log4j2 log files
└── pom.xml                                ← Maven dependencies
```

---

## 🔧 Technology Stack

| Layer         | Tool                          | Version |
|---------------|-------------------------------|---------|
| Language      | Java                          | 11+     |
| Build         | Maven                         | 3.8+    |
| Web Driver    | Selenium WebDriver            | 4.15.0  |
| Mobile Driver | Appium Java Client            | 8.6.0   |
| Test Runner   | TestNG                        | 7.7.1   |
| Driver Mgmt   | WebDriverManager              | 5.6.3   |
| Reporting     | ExtentReports                 | 5.0.9   |
| Logging       | Log4j2                        | 2.22.1  |

---

## ⚙️ Setup Instructions

### 1. Clone & Install
```bash
git clone <repository-url>
cd ecommerce-automation
mvn clean install
```

### 2. Configure `src/test/resources/config.properties`
Edit the file to match your environment:
```properties
# Web
browser=chrome
url=https://www.restaurantware.com/

# Android
android.deviceName=emulator-5554        # from: adb devices
android.appPackage=com.your.app
android.appActivity=com.your.app.MainActivity

# iOS
ios.deviceName=iPhone 15
ios.bundleId=com.your.app

# Appium
appiumServerUrl=http://127.0.0.1:4723
```

### 3. For Mobile Tests — Start Prerequisites
```bash
# Android: confirm emulator/device is visible
adb devices

# Start Appium server (required for Android + iOS + Mobile Web)
appium --port 4723

# iOS: Open Xcode Simulator first, then start Appium
```

---

## 🚀 Running Tests

```bash
# Run ALL platforms (web + android + ios + mobile_web)
mvn clean test

# Run ONLY web tests
mvn clean test -Dtest=HomePageTests,SearchPageTests

# Run ONLY Android tests
mvn clean test -Dtest=AndroidHomeTests

# Run ONLY iOS tests
mvn clean test -Dtest=IOSHomeTests

# Run ONLY Mobile Web tests
mvn clean test -Dtest=MobileWebHomeTests

# Run via IntelliJ / Eclipse:
# Right-click testng.xml → Run
```

---

## 📊 Test Reports

After running tests, open the HTML report:
```
reports/TestReport_<timestamp>.html
```

Screenshots on failure are saved to:
```
screenshots/<TestName>_<timestamp>.png
```

---

## 🧱 Framework Design Principles

### Page Object Model (POM)
- **Locators** → `locators/` package (WHAT element)
- **Page actions** → `pages/` package (HOW to interact)
- **Assertions** → `tests/` package (WHAT to verify)

### Zero Flakiness Strategy
| Problem | Solution |
|---|---|
| StaleElementReferenceException | `ExceptionHandler` retries with fresh `findElement()` |
| Element not ready yet | `WaitUtils.fluentWait()` polls every 500ms |
| Click intercepted by overlay | Auto-fallback to `JavascriptExecutor.click()` |
| Parallel test driver conflicts | `ThreadLocal<WebDriver>` in `DriverFactory` |
| Flaky environment issues | `RetryAnalyzer` retries up to `maxRetry` times |
| Long list scrolling (Android) | `androidScrollToText()` uses native UiScrollable API |

### Fluent Page Object Pattern
Methods that navigate to another page return the next page object:
```java
// Reads like plain English:
CartPage cart = homePage.searchFor("plates")   // → SearchPage
                        .clickFirstProduct()    // → ProductPage
                        .addToCart();           // → CartPage

Assert.assertEquals(cart.getItemCount(), 1);
```

---

## 🧪 Writing New Tests

### 1. Add a new web page
```
locators/web/NewPageLocators.java    ← add locators here
pages/web/NewPage.java               ← add actions here
tests/web/NewPageTests.java          ← add @Test methods here
```

### 2. Add a new Android screen
```
locators/mobile/android/AndroidNewLocators.java
pages/mobile/android/AndroidNewPage.java
tests/mobile/AndroidNewTests.java
```

### 3. Register in testng.xml
```xml
<class name="com.ecommerce.tests.web.NewPageTests"/>
```

---

## 👨‍💻 Author

Framework designed by Anish Kumar — Automation Lead  
Java · Selenium · Appium · TestNG · Page Object Model

---

## 📜 License
Internal automation use only. All rights reserved.
