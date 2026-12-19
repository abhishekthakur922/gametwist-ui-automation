package gametwist.utils;

import gametwist.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** The only waiting mechanism: no implicit waits, no sleeps. Stale elements are ignored, as the site re-renders often. */
public class WaitUtils {

    private final WebDriver driver;
    private final Duration defaultTimeout;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.defaultTimeout = ConfigReader.getSeconds("timeout.explicit");
    }

    public <T> T until(ExpectedCondition<T> condition) {
        return until(condition, defaultTimeout);
    }

    public <T> T until(ExpectedCondition<T> condition, Duration timeout) {
        return new WebDriverWait(driver, timeout)
                .ignoring(StaleElementReferenceException.class)
                .until(condition);
    }

    /** Like until(), but returns false instead of throwing on timeout. */
    public boolean isMetWithin(ExpectedCondition<?> condition, Duration timeout) {
        try {
            until(condition, timeout);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    public WebElement visible(By locator) {
        return until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement clickable(By locator) {
        return until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement present(By locator) {
        return until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public void invisible(By locator) {
        until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public void urlContains(String fragment) {
        until(ExpectedConditions.urlContains(fragment));
    }

    public void textToBe(By locator, String text) {
        until(ExpectedConditions.textToBe(locator, text));
    }

    public void pageLoaded() {
        until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}
