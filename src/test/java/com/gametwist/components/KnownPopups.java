package com.gametwist.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Promotional overlays that the site shows at unpredictable moments (e.g. the daily
 * "Wheel of Fortune" for new players) and that block clicks on the page underneath.
 * <p>
 * Only these known, harmless promotions are dismissed. An unknown overlay is NOT touched,
 * so the click still fails and the problem stays visible.
 * <p>
 * Deliberately not a {@code BasePage}: it is called from inside {@code BasePage.click()},
 * so it uses plain WebDriver calls to avoid recursion.
 */
public final class KnownPopups {

    private static final Logger LOG = LoggerFactory.getLogger(KnownPopups.class);

    private static final List<By> CLOSE_BUTTONS = List.of(
            // Daily "Wheel of Fortune": round close (x) button next to the wheel
            By.xpath("//*[contains(@class,'wheel') or contains(@class,'fortune')]//*[contains(@class,'close')]"),
            // "Bonus Twists! ... Collect" reward dialog
            By.xpath("//div[contains(@class,'c-modal')]//*[self::button or self::a][normalize-space()='Collect']"));

    private KnownPopups() {
    }

    /** Clicks the close/collect button of every visible known popup. Returns true if one was dismissed. */
    public static boolean dismissVisible(WebDriver driver) {
        boolean dismissed = false;
        for (By closeButton : CLOSE_BUTTONS) {
            for (WebElement button : driver.findElements(closeButton)) {
                if (tryClick(button)) {
                    LOG.info("Dismissed promotional popup via {}", closeButton);
                    dismissed = true;
                }
            }
        }
        return dismissed;
    }

    private static boolean tryClick(WebElement button) {
        try {
            if (button.isDisplayed()) {
                button.click();
                return true;
            }
        } catch (WebDriverException e) {
            // Popup is animating or was already removed; the caller's wait will try again
            LOG.debug("Could not click popup button yet: {}", e.getMessage());
        }
        return false;
    }
}
