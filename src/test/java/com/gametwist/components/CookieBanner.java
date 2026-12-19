package com.gametwist.components;

import com.gametwist.config.ConfigReader;
import com.gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The OneTrust cookie consent banner shown on the first visit. */
public class CookieBanner extends BasePage {

    private static final Logger LOG = LoggerFactory.getLogger(CookieBanner.class);

    private static final By BANNER = By.id("onetrust-banner-sdk");
    private static final By ACCEPT_ALL_BUTTON = By.id("onetrust-accept-btn-handler");

    /** Accepts all cookies if the banner shows up; does nothing if consent was already given. */
    public void acceptIfPresent() {
        if (isDisplayedWithin(ACCEPT_ALL_BUTTON, ConfigReader.getSeconds("timeout.popup"))) {
            click(ACCEPT_ALL_BUTTON);
            waits.invisible(BANNER);
            LOG.info("Cookie banner accepted");
        } else {
            LOG.info("No cookie banner displayed");
        }
    }
}
