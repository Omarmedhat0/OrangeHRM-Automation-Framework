package utilities;

import config.ConfigReader;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.interactions.WheelInput;
import org.openqa.selenium.support.ui.Select;

import java.time.Duration;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/**
 * PageBase:
 * - Contains all common Selenium actions (click, type, waits, JS, dropdowns,
 * frames, windows, alerts, etc.)
 * - Uses explicit waits only (no implicit)
 * - Includes retry for StaleElementReferenceException
 */
public abstract class PageBase {

    protected final WebDriver driver;
    protected final Waits waits;
    protected final Duration timeout;
    protected final By menuButton = By.xpath("//button[@aria-label='menu']");
    private final By pageLoader = By.cssSelector(".oxd-form-loader");

    protected PageBase(WebDriver driver) {
        this.driver = driver;
        this.timeout = Duration.ofSeconds(ConfigReader.getInt("timeoutSeconds"));
        this.waits = new Waits(driver, timeout);
    }

    // -------------------- Find Elements --------------------
    protected List<WebElement> findAllElements(By locator) {
        driver.findElements(locator);
        try {
            return driver.findElements(locator);
        } catch (NoSuchElementException e) {
            return List.of();
        }
    }

    protected WebElement findAnElement(By locator) {
        try {
            return driver.findElement(locator);
        } catch (NoSuchElementException e) {
            return null;
        }
    }

    protected WebElement findAnElementInstantly(By locator) {
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
        try {
            return driver.findElement(locator);
        } catch (NoSuchElementException e) {
            return null;
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("timeoutSeconds"))); // restore
                                                                                                                  // your
                                                                                                                  // default
        }
    }

    protected WebElement findAnElementInstantly(WebElement parent, By locator) {
        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(500));
        try {
            return parent.findElement(locator);
        } catch (NoSuchElementException e) {
            return null;
        } finally {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(ConfigReader.getInt("timeoutSeconds"))); // restore
                                                                                                                  // your
                                                                                                                  // default
        }
    }

    protected WebElement findAnElement(WebElement parent, By locator) {
        return parent.findElement(locator);
    }

    private By getMenuItem(String menuName) {
    return By.xpath("//ul[@class='oxd-main-menu']//span[text()='" + menuName + "']");
}
    private By getTabItem(String tabName) {
        return By.xpath("//*[@class='oxd-topbar-body-nav-tab-item' and normalize-space(text())='" + tabName + "']");
    }

    // -------------------- Wait wrappers --------------------
    protected WebElement waitForVisibility(By locator) {
        waits.waitForINVisibility(pageLoader);
        return waits.waitForVisibility(locator);
    }
    protected Boolean waitForValue(By locator, String value) {
        return waits.waitForValue(locator, value);
    }

    protected String getValue(By locator) {
        return waitForVisibility(locator).getDomProperty("value");
}

    protected boolean waitForInVisibility(By locator) {
        return waits.waitForINVisibility(locator);
    }

    protected WebElement waitForClickable(By locator) {
        return waits.waitForClickable(locator);
    }

    protected WebElement waitForPresence(By locator) {
        return waits.waitForPresence(locator);
    }

    protected boolean isElementVisible(By locator, long timeoutMillis) {
        return waits.isVisible(locator, timeoutMillis);
    }

    protected boolean isElementIsNotVisible(By locator, long timeoutMillis) {
        return waits.isNotVisible(locator, timeoutMillis);
    }

    protected boolean isElementDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (StaleElementReferenceException e) {
            return false;
        }
    }

    protected boolean isElementPresence(By locator, long timeoutMillis) {
        return waits.isPresence(locator, timeoutMillis);
    }

    protected boolean waitForAtLeastOneElement(By locator) {
        return fluentWait(
                driver -> !driver.findElements(locator).isEmpty(),
                timeout,
                Duration.ofMillis(200));
    }

    protected boolean waitForAllElementsToContainText(By locator, String expectedText) {
        return fluentWait(
                driver -> {
                    List<WebElement> elements = driver.findElements(locator);
                    return !elements.isEmpty()
                            && elements.stream()
                            .allMatch(element -> element.getText().contains(expectedText));
                },
                timeout,
                Duration.ofMillis(200));
    }

    protected boolean waitForRowsToHaveRequiredCells(
            By rowLocator,
            By cellLocator,
            int minimumCellCount,
            int... requiredCellIndexes) {
        return fluentWait(
                driver -> {
                    List<WebElement> rows = driver.findElements(rowLocator);
                    if (rows.isEmpty()) {
                        return false;
                    }

                    for (WebElement row : rows) {
                        List<WebElement> cells = row.findElements(cellLocator);
                        if (cells.size() < minimumCellCount || row.getText().trim().isEmpty()) {
                            return false;
                        }

                        for (int cellIndex : requiredCellIndexes) {
                            if (cells.get(cellIndex).getText().trim().isEmpty()) {
                                return false;
                            }
                        }
                    }

                    return true;
                },
                timeout,
                Duration.ofMillis(200));
    }

    protected void refreshPage() {
        driver.navigate().refresh();
    }
    protected void waitUntil(Function<WebDriver, Boolean> condition) {
        waits.waitForCondition(condition);
    }

    // -------------------- Core Actions --------------------
    protected WebElement clickonElement(By locator) {
        WebElement tempEl = waitForClickable(locator);
        tempEl.click();
        return tempEl;
    }

    protected void clickonElement(WebElement element) {
        element.click();
    }

    protected void clickWithRetry(By locator) {
        waits.fluentWait((WebDriver d) -> {
            try {
                WebElement el = d.findElement(locator);
                el.click();
                return true;
            } catch (StaleElementReferenceException | ElementClickInterceptedException e) {
                return false;
            }
        }, Duration.ofSeconds(10), Duration.ofMillis(100));
    }

    protected boolean waitForElementVisibleLocally(By locator, Duration timeout, Duration polling) {
        try {
            return waits.fluentWait((WebDriver d) -> {
                WebElement el = d.findElement(locator);
                return el.isDisplayed();
            }, timeout, polling);
        } catch (TimeoutException e) {
            return false;
        }
    }

    protected boolean waitForTextToChange(By locator, String oldText, Duration timeout, Duration polling) {
        try {
            return waits.fluentWait((WebDriver d) -> !d.findElement(locator).getText().equals(oldText), timeout,
                    polling);
        } catch (TimeoutException | StaleElementReferenceException e) {
            return false;
        }
    }

    protected void javascriptClick(By locator) {
        WebElement el = waitForPresence(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void type(By locator, String text) {

        WebElement el = waitForVisibility(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected void clear(By locator) {
        waitForVisibility(locator).clear();
    }

    protected void clearInput(By locator) {
        waits.waitForINVisibility(pageLoader);
        WebElement element = waitForVisibility(locator);
        element.click();
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.BACK_SPACE);

        fluentWait(
                driver -> {
                    try {
                        String value = driver.findElement(locator).getAttribute("value");
                        return value != null && value.isEmpty();
                    } catch (RuntimeException exception) {
                        return false;
                    }
                },
                timeout,
                Duration.ofMillis(200));
    }

    protected String getText(By locator) {
        return waitForVisibility(locator).getText();
    }

    protected String getAttribute(By locator, String attribute) {
        return waitForPresence(locator).getAttribute(attribute);
    }

    protected boolean isClicked(By locator) {
        return waitForPresence(locator).isSelected();
    }

    // -------------------- Scrolling / Hover --------------------
    protected void scrollToElement(By locator) {
        scrollToElement(waitForPresence(locator));
    }

    protected void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                element);
    }

    protected long getHorizontalScrollPosition(WebElement scrollElement) {
        return ((Number) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].scrollLeft;", scrollElement))
                .longValue();
    }

    protected long getVerticalScrollPosition(WebElement scrollElement) {
        return ((Number) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].scrollTop;", scrollElement))
                .longValue();
    }

    protected void scrollRightInTheGridByPixels(WebElement scrollElement, long pixels) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollTo({ left: arguments[0].scrollLeft + arguments[1]  });",
                scrollElement, pixels);
    }

    protected void scrollLeftInTheGridByPixels(WebElement scrollElement, long pixels) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollTo({ left: arguments[0].scrollLeft - arguments[1]  });",
                scrollElement, pixels);
    }

    protected void scrollDownInTheGridByPixels(WebElement scrollElement, long pixels) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollTo({ top: arguments[0].scrollTop + arguments[1]  });",
                scrollElement,
                pixels);
    }

    protected void scrollUpInTheGridByPixels(WebElement scrollElement, long pixels) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollTo({ top: arguments[0].scrollTop - arguments[1]  });",
                scrollElement,
                pixels);
    }

    protected void scrollDownByTheEndOfTheGrid(WebElement scrollElement) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollTo({ top: arguments[0].scrollHeight  });",
                scrollElement);
    }

    protected void scrollUpByTheTopOfTheGrid(WebElement scrollElement) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollTo({ top: 0  });",
                scrollElement);
    }

    protected void hover(By locator) {
        WebElement el = waitForPresence(locator);
        new Actions(driver).moveToElement(el).perform();
    }

    protected void sendKeysWithAction(WebElement element, Keys key) {
        new Actions(driver).moveToElement(element).sendKeys(key).perform();
    }

    // -------------------- Dropdown --------------------
    protected void selectByVisibleText(By locator, String text) {
        WebElement el = waitForPresence(locator);
        new Select(el).selectByVisibleText(text);
    }

    protected void selectByValue(By locator, String value) {
        WebElement el = waitForPresence(locator);
        new Select(el).selectByValue(value);
    }

    protected void selectByIndex(By locator, int index) {
        WebElement el = waitForPresence(locator);
        new Select(el).selectByIndex(index);
    }

    // -------------------- Keyboard & Mouse --------------------
    protected void sendKeys(By locator, Keys key) {
        waitForVisibility(locator).sendKeys(key);
    }

    protected void sendKeys(By locator, int key) {
        waitForVisibility(locator).sendKeys(Keys.valueOf(String.valueOf(key)));
    }

    protected void sendKeys(By locator, double key) {
        WebElement el = waitForVisibility(locator);
        el.clear();
        el.sendKeys(String.valueOf(key));
    }

    protected void sendKeys(WebElement element, Keys key) {
        element.sendKeys(key);
    }

    protected void forceSendKeys(WebElement element, Keys key) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].setAttribute('tabindex', '0'); arguments[0].focus();",
                element);
        sendKeys(element, key);
    }

    protected void actionClick(By locator) {
        WebElement el = waitForClickable(locator);
        new Actions(driver).moveToElement(el).click().perform();
    }

    // -------------------- Alerts --------------------
    protected Alert waitForAlert() {
        return waits.waitForAlert();
    }

    protected void acceptAlert() {
        waitForAlert().accept();
    }

    protected void dismissAlert() {
        waitForAlert().dismiss();
    }

    protected String getAlertText() {
        return waitForAlert().getText();
    }

    // -------------------- Frames --------------------
    protected void switchToFrame(By locator) {
        WebElement frame = waitForPresence(locator);
        driver.switchTo().frame(frame);
    }

    protected void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    // -------------------- Windows --------------------
    protected void switchToNewWindow() {
        String current = driver.getWindowHandle();
        Set<String> handles = driver.getWindowHandles();
        for (String h : handles) {
            if (!h.equals(current)) {
                driver.switchTo().window(h);
                return;
            }
        }
        throw new NoSuchWindowException("No new window found.");
    }

    protected void switchToWindowByTitle(String title) {
        String current = driver.getWindowHandle();
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            if (driver.getTitle().equals(title))
                return;
        }
        driver.switchTo().window(current);
        throw new NoSuchWindowException("No window with title: " + title);
    }

    // -------------------- Fluent Wait --------------------
    protected <T> T fluentWait(Function<WebDriver, T> condition, Duration timeout, Duration polling) {
        return waits.fluentWait(condition, timeout, polling);
    }

    // -------------------- Helper General Functions --------------------

    protected void navigateToPage(String menuName) {
        clickonElement(getMenuItem(menuName));
    }

    protected void navigateToTab(String tabNam)
    {
        clickonElement(getTabItem(tabNam));
    }



    protected void clickOnSideBarMenu() {
        clickonElement(menuButton);
        waitForVisibility(menuButton);
    }

    protected boolean isHighlighted(By locator) {
        try {
            WebElement element = waitForVisibility(locator);
            return "page".equals(element.getAttribute("aria-current"));
        } catch (Exception e) {
            return false;
        }
    }

}
