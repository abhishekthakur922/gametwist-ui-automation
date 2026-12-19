package com.gametwist.components;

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
 * Promotional dialogs that the site pushes at unpredictable moments, mostly to new players:
 * the daily "Wheel of Fortune", a "Bonus Twists! Collect" dialog and a "Newsletter &amp; Exclusive
 * Offers" prompt. The site shows one dialog at a time, so such a popup can block clicks or
 * even replace a dialog the test has just opened.
 * <p>
 * Only these known promotions are handled. An unknown overlay is NOT touched, so the click
 * still fails and the problem stays visible.
 * <p>
 * Deliberately not a {@code BasePage}: it is called from inside {@code BasePage.click()},
 * so it uses plain WebDriver calls to avoid recursion.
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

    /** Handles every visible known popup. Returns true if at least one was dismissed. */
    public static boolean dismissVisible(WebDriver driver) {
        boolean dismissed = false;
        for (By closeButton : List.of(WHEEL_OF_FORTUNE_CLOSE, BONUS_COLLECT)) {
            dismissed |= clickIfVisible(driver, closeButton);
        }
        dismissed |= declineMarketingPromptIfVisible(driver);
        return dismissed;
    }

    /**
     * Waits until the promotional popups have stopped arriving: every visible known popup is
     * handled, and the wait ends once none has appeared for {@code quietPeriod}. Fails if popups
     * keep coming for longer than {@code timeout}. Call this before opening one of our own dialogs,
     * because the site would otherwise replace our dialog with a freshly pushed promotion.
     */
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
                // Popup is animating or was already removed; the caller's wait will try again
                LOG.debug("Could not click popup element yet: {}", e.getMessage());
            }
        }
        return false;
    }

    /**
     * The "Newsletter &amp; Exclusive Offers" prompt hides its close (x) button, so it can only be
     * answered. We pick the neutral answers "Not now, remind me later" and "I opt out of the
     * benefits", which keep the account defaults (both consents declined). The radio buttons are
     * transparent custom controls, so they are selected with a JavaScript click (as the terms checkbox).
     */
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
