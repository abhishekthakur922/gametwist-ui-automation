package gametwist.hooks;

import gametwist.components.CookieBanner;
import gametwist.data.PlayerFactory;
import gametwist.driver.DriverManager;
import gametwist.pages.HomePage;
import gametwist.utils.ScreenshotUtils;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Hooks {

    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);

    /** Runs first, so a scenario without credentials is skipped before a browser starts. */
    @Before(value = "@existing-player", order = 0)
    public void requireExistingPlayerCredentials() {
        PlayerFactory.existingPlayer();
    }

    @Before(order = 1)
    public void startBrowser(Scenario scenario) {
        LOG.info("=== Scenario started: {} {}", scenario.getName(), scenario.getSourceTagNames());
        DriverManager.startDriver();
        new HomePage().open();
        new CookieBanner().acceptIfPresent();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                attachFailureEvidence(scenario);
            }
        } finally {
            DriverManager.quitDriver();
            LOG.info("=== Scenario finished: {} -> {}", scenario.getName(), scenario.getStatus());
        }
    }

    private void attachFailureEvidence(Scenario scenario) {
        try {
            WebDriver driver = DriverManager.getDriver();
            scenario.attach(ScreenshotUtils.capture(driver, scenario.getName()), "image/png", "Screenshot at failure");
            // Page HTML helps to find the locator of a new popup
            scenario.attach(driver.getPageSource(), "text/html", "Page source at failure");
        } catch (WebDriverException e) {
            // e.g. the browser crashed; keep the original failure
            LOG.warn("Could not capture failure evidence", e);
        }
    }
}
