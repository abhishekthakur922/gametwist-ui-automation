package com.gametwist.components;

import com.gametwist.config.ConfigReader;
import com.gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * "Bonus Twists!" reward dialog. It appears once, after a player's first newsletter subscription,
 * and covers the page, so it must be closed before continuing.
 */
public class BonusRewardModal extends BasePage {

    private static final Logger LOG = LoggerFactory.getLogger(BonusRewardModal.class);

    private static final By COLLECT_BUTTON =
            By.xpath("//div[contains(@class,'c-modal')]//*[self::button or self::a][normalize-space()='Collect']");

    public void collectIfPresent() {
        if (isDisplayedWithin(COLLECT_BUTTON, ConfigReader.getSeconds("timeout.popup"))) {
            click(COLLECT_BUTTON);
            waits.invisible(COLLECT_BUTTON);
            LOG.info("Bonus reward dialog collected and closed");
        }
    }
}
