package com.gametwist.driver;

import com.gametwist.config.ConfigReader;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Creates configured {@link WebDriver} instances.
 * <p>
 * Driver binaries are resolved by Selenium Manager (built into Selenium 4.6+), so no manual
 * driver downloads or WebDriverManager are needed. Implicit waits are deliberately left at 0:
 * the framework only uses explicit waits.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver createDriver() {
        BrowserType browser = BrowserType.from(ConfigReader.get("browser"));
        boolean headless = ConfigReader.getBoolean("headless");
        LOG.info("Starting {} (headless={})", browser, headless);

        WebDriver driver = switch (browser) {
            case CHROME -> new ChromeDriver(chromeOptions(headless));
            case FIREFOX -> new FirefoxDriver(firefoxOptions(headless));
            case EDGE -> new EdgeDriver(edgeOptions(headless));
        };

        driver.manage().timeouts().pageLoadTimeout(ConfigReader.getSeconds("timeout.page.load"));
        // Desktop layout is required: on narrow screens the site switches to a mobile header.
        driver.manage().window().setSize(new Dimension(
                ConfigReader.getInt("window.width"), ConfigReader.getInt("window.height")));
        return driver;
    }

    private static ChromeOptions chromeOptions(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--lang=en-GB", "--disable-notifications", "--no-first-run");
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addPreference("intl.accept_languages", "en-GB");
        options.addPreference("dom.webnotifications.enabled", false);
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--lang=en-GB", "--disable-notifications", "--no-first-run");
        return options;
    }
}
