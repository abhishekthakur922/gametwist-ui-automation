package gametwist.pages;

import gametwist.components.KnownPopups;
import gametwist.driver.DriverManager;
import gametwist.utils.WaitUtils;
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

/** Parent of all pages and components. Actions take a By, so elements are always looked up fresh. */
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

    /** Clicks the element; if something covers it, closes known popups and retries. */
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

    /** Some controls ignore clicks until Vue.js attaches their handlers, so retry until the click has an effect. */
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

    /** Only for controls that are invisible and cannot be clicked natively. */
    protected void jsClick(By locator) {
        WebElement element = waits.present(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    /** clear() is not enough after browser autofill, so leftover characters are deleted first. */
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

    protected String nonBlankTextOf(By locator) {
        return waits.until(d -> {
            String text = d.findElement(locator).getText().trim();
            return text.isEmpty() ? null : text;
        });
    }

    /** Reads the live DOM value, which also works for disabled fields. */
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
