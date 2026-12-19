package gametwist.components;

import gametwist.config.ConfigReader;
import gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CookieBanner extends BasePage {

    private static final Logger LOG = LoggerFactory.getLogger(CookieBanner.class);

    private static final By BANNER = By.id("onetrust-banner-sdk");
    private static final By ACCEPT_ALL_BUTTON = By.id("onetrust-accept-btn-handler");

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
