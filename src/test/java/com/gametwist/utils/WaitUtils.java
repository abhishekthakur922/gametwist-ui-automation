package com.gametwist.utils;

import com.gametwist.config.ConfigReader;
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

/**
 * Explicit-wait helpers built on {@link WebDriverWait}.
 * <p>
 * This is the only waiting mechanism in the framework: no implicit waits and no Thread.sleep.
 * Every wait ignores {@link StaleElementReferenceException}, because this Vue.js site often
 * re-renders an element between "find" and "use".
 */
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

    /** Returns true if the condition is met within the timeout, false otherwise (never throws a timeout). */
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

    /** Waits until the browser reports the document as fully loaded. */
    public void pageLoaded() {
        until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}
