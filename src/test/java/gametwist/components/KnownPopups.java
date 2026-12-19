package gametwist.components;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Closes the promotional dialogs the site pushes at random. Unknown overlays are left alone,
 * so they still fail the test. Not a BasePage, because BasePage.click() calls it.
 */
public final class KnownPopups {

    private static final Logger LOG = LoggerFactory.getLogger(KnownPopups.class);

    private static final By WHEEL_OF_FORTUNE_CLOSE = By.cssSelector(".c-dialogs [data-id='daily'] a.c-wheel__btn-close");
    private static final By BONUS_COLLECT =
            By.xpath("//div[contains(@class,'c-modal')]//*[self::button or self::a][normalize-space()='Collect']");

    private static final String MARKETING_PROMPT = ".c-dialogs [data-id='marketing-profiling'] ";
    private static final By MARKETING_NEWSLETTER_NOT_NOW = By.cssSelector(MARKETING_PROMPT + "input[name='receiveEmail'][value='false']");
    private static final By MARKETING_PERSONALISATION_OPT_OUT = By.cssSelector(MARKETING_PROMPT + "input[name='marketingConsent'][value='false']");
    private static final By MARKETING_CONFIRM = By.cssSelector(MARKETING_PROMPT + "button[type='submit']");

    private static final Duration POLL_INTERVAL = Duration.ofMillis(300);

    private KnownPopups() {
    }

    public static boolean dismissVisible(WebDriver driver) {
        boolean dismissed = false;
        for (By closeButton : List.of(WHEEL_OF_FORTUNE_CLOSE, BONUS_COLLECT)) {
            dismissed |= clickIfVisible(driver, closeButton);
        }
        dismissed |= declineMarketingPromptIfVisible(driver);
        return dismissed;
    }

    /** Waits until no new popup has appeared for quietPeriod, so none can replace our own dialog. */
    public static void settle(WebDriver driver, Duration quietPeriod, Duration timeout) {
        AtomicLong lastPopupAt = new AtomicLong(System.nanoTime());
        new WebDriverWait(driver, timeout)
                .pollingEvery(POLL_INTERVAL)
                .withMessage("promotional popups kept appearing")
                .until(d -> {
                    if (dismissVisible(d)) {
                        lastPopupAt.set(System.nanoTime());
                    }
                    return System.nanoTime() - lastPopupAt.get() >= quietPeriod.toNanos();
                });
    }

    private static boolean clickIfVisible(WebDriver driver, By locator) {
        for (WebElement element : driver.findElements(locator)) {
            try {
                if (element.isDisplayed()) {
                    element.click();
                    LOG.info("Dismissed promotional popup via {}", locator);
                    return true;
                }
            } catch (WebDriverException e) {
                // Still animating or already gone; the caller retries
                LOG.debug("Could not click popup element yet: {}", e.getMessage());
            }
        }
        return false;
    }

    /** This prompt has no close button, so answer it neutrally: "not now" and "opt out". */
    private static boolean declineMarketingPromptIfVisible(WebDriver driver) {
        List<WebElement> confirm = driver.findElements(MARKETING_CONFIRM);
        try {
            if (confirm.isEmpty() || !confirm.get(0).isDisplayed()) {
                return false;
            }
            ((JavascriptExecutor) driver).executeScript("arguments[0].click(); arguments[1].click();",
                    driver.findElement(MARKETING_NEWSLETTER_NOT_NOW), driver.findElement(MARKETING_PERSONALISATION_OPT_OUT));
            confirm.get(0).click();
            LOG.info("Answered the 'Newsletter & Exclusive Offers' prompt with 'not now' / 'opt out'");
            return true;
        } catch (WebDriverException e) {
            LOG.debug("Could not answer the marketing prompt yet: {}", e.getMessage());
            return false;
        }
    }
}
