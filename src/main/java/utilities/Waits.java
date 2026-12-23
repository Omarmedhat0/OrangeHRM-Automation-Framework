package utilities;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.function.Function;


public class Waits {

    private final WebDriver driver;
    private final Duration timeout;

    public Waits(WebDriver driver, Duration timeout) {
        this.driver = driver;
        this.timeout = timeout;
    }

    public WebElement waitForVisibility(By locator) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    public boolean waitForINVisibility (By locator) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }


    public WebElement waitForClickable(By locator) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForPresence(By locator) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    protected void waitForCondition(Function<WebDriver, Boolean> condition) {
        new WebDriverWait(driver, (timeout)).until(condition);
    }

    public Alert waitForAlert() {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.alertIsPresent());
    }

    public boolean isVisible(By locator, long timeoutMillis) {
        try {
            new WebDriverWait(driver, Duration.ofMillis(timeoutMillis))
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public boolean isPresence(By locator, long timeoutMillis) {
        try {
            new WebDriverWait(driver, Duration.ofMillis(timeoutMillis))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public boolean isNotVisible(By locator, long timeoutMillis) {
        try {
            new WebDriverWait(driver, Duration.ofMillis(timeoutMillis))
                    .until(ExpectedConditions.invisibilityOfElementLocated(locator));
            return true;
        } catch (org.openqa.selenium.TimeoutException e) {
            return false;
        }
    }

    public <T> T fluentWait(Function<WebDriver, T> condition, Duration timeout, Duration polling ) {
        return new FluentWait<>(driver)
                .withTimeout(timeout)
                .pollingEvery(polling)
                .ignoring(NoSuchElementException.class)
                .ignoring(StaleElementReferenceException.class)
                .until(condition);
    }

    public Boolean waitForValue(By locator, String value) {
        return new WebDriverWait(driver, timeout)
                .until(ExpectedConditions.attributeToBe(locator, "value", value));
    }

}
