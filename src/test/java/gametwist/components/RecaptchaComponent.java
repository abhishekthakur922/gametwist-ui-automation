package gametwist.components;

import gametwist.config.ConfigReader;
import gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Never bypassed: "manual" waits for a human, "none" is for environments without a CAPTCHA. */
public class RecaptchaComponent extends BasePage {

    private static final Logger LOG = LoggerFactory.getLogger(RecaptchaComponent.class);

    private static final By CAPTCHA_FRAME = By.cssSelector("iframe[src*='recaptcha/api2/anchor']");
    private static final By RESPONSE_TOKEN = By.name("g-recaptcha-response");

    public void waitUntilSolved() {
        String mode = ConfigReader.get("captcha.mode");
        if ("none".equalsIgnoreCase(mode)) {
            LOG.info("captcha.mode=none: assuming the environment has no CAPTCHA");
            return;
        }
        if (!"manual".equalsIgnoreCase(mode)) {
            throw new IllegalArgumentException("Unknown captcha.mode '" + mode + "'. Use 'manual' or 'none'.");
        }
        if (ConfigReader.getBoolean("headless")) {
            throw new IllegalStateException("Registration is protected by reCAPTCHA and captcha.mode=manual needs a "
                    + "human. Run with -Dheadless=false, or use -Dcaptcha.mode=none on an environment without CAPTCHA.");
        }

        WebElement frame = waits.visible(CAPTCHA_FRAME);
        new Actions(driver).scrollToElement(frame).perform();
        int timeout = ConfigReader.getInt("captcha.timeout");
        LOG.warn(">>> ACTION REQUIRED: tick \"I'm not a robot\" in the browser window (waiting up to {}s) <<<", timeout);

        // The widget writes a token into a hidden textarea once the challenge is solved
        waits.until(d -> !valueOf(RESPONSE_TOKEN).isBlank(), ConfigReader.getSeconds("captcha.timeout"));
        LOG.info("reCAPTCHA solved, continuing");
    }
}
