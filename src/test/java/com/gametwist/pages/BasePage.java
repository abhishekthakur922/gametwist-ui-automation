package com.gametwist.pages;

import com.gametwist.components.KnownPopups;
import com.gametwist.driver.DriverManager;
import com.gametwist.utils.WaitUtils;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Parent of every page object and component.
 * <p>
 * Holds the driver and reusable, wait-aware actions, so page objects only describe
 * locators and business actions. All actions take a {@link By} instead of a WebElement,
 * so the element is looked up fresh each time (no stale references).
 */
public abstract class BasePage {

    private static final Logger LOG = LoggerFactory.getLogger(BasePage.class);
    private static final int CLICK_UNTIL_ATTEMPTS = 3;
    private static final Duration CLICK_UNTIL_WAIT = Duration.ofSeconds(5);

    protected final WebDriver driver;
    protected final WaitUtils waits;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.waits = new WaitUtils(driver);
    }

    /**
     * Clicks an element once it is clickable. If something covers it (a closing animation or a
     * known promotional popup), the popup is dismissed and the click retried until the explicit
     * timeout expires. On timeout the error names the element that kept intercepting the click.
     */
    protected void click(By locator) {
        AtomicReference<String> lastInterception = new AtomicReference<>("none");
        try {
            waits.until(d -> {
                try {
                    waits.clickable(locator).click();
                    return true;
                } catch (ElementClickInterceptedException e) {
                    lastInterception.set(e.getRawMessage());
                    KnownPopups.dismissVisible(d);
                    return false;
                }
            });
        } catch (TimeoutException e) {
            throw new TimeoutException("Could not click " + locator + ". Last interception: " + lastInterception.get(), e);
        }
    }

    /**
     * Clicks a JavaScript-driven control and verifies it had the expected effect, retrying a few times.
     * <p>
     * Some controls on this site are rendered before their Vue.js click handlers are attached,
     * so a click right after page load can be silently ignored, and a promotional popup can
     * replace a dialog right after it opened. Retrying a bounded number of times (closing known
     * popups in between, and failing loudly after that) is more honest than a fixed sleep.
     */
    protected void clickUntil(By locator, ExpectedCondition<?> expectedOutcome) {
        for (int attempt = 1; attempt <= CLICK_UNTIL_ATTEMPTS; attempt++) {
            KnownPopups.dismissVisible(driver);
            click(locator);
            if (waits.isMetWithin(expectedOutcome, CLICK_UNTIL_WAIT)) {
                return;
            }
            LOG.warn("Click on {} had no visible effect (attempt {}/{})", locator, attempt, CLICK_UNTIL_ATTEMPTS);
        }
        throw new IllegalStateException("Clicking " + locator + " did not lead to: " + expectedOutcome);
    }

    /** JavaScript click. Only for controls that are styled invisible and cannot be clicked natively. */
    protected void jsClick(By locator) {
        WebElement element = waits.present(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    /**
     * Replaces the field's content with the given text.
     * {@code clear()} alone is not enough when the browser autofilled the field,
     * so any leftover characters are deleted before typing.
     */
    protected void type(By locator, String text) {
        WebElement field = waits.visible(locator);
        field.clear();
        String leftover = field.getDomProperty("value");
        if (leftover != null && !leftover.isEmpty()) {
            field.sendKeys(Keys.END, Keys.BACK_SPACE.toString().repeat(leftover.length()));
        }
        field.sendKeys(text);
    }

    protected void selectByValue(By locator, String value) {
        new Select(waits.visible(locator)).selectByValue(value);
    }

    protected Select select(By locator) {
        return new Select(waits.visible(locator));
    }

    protected String textOf(By locator) {
        return waits.visible(locator).getText().trim();
    }

    /** Waits until the element shows some text (it is often filled in after being rendered) and returns it. */
    protected String nonBlankTextOf(By locator) {
        return waits.until(d -> {
            String text = d.findElement(locator).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }

    /** Current value of an input/select, read from the live DOM property (works for disabled fields too). */
    protected String valueOf(By locator) {
        String value = waits.present(locator).getDomProperty("value");
        return value == null ? "" : value;
    }

    protected boolean isDisplayed(By locator) {
        return driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed);
    }

    protected boolean isDisplayedWithin(By locator, Duration timeout) {
        return waits.isMetWithin(ExpectedConditions.visibilityOfElementLocated(locator), timeout);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }
}
