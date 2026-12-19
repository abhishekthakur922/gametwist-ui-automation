package gametwist.pages;

import gametwist.components.KnownPopups;
import gametwist.components.NewsletterConsentModal;
import gametwist.components.SecurityQuestionModal;
import gametwist.config.ConfigReader;
import gametwist.data.ConsentStatus;
import org.openqa.selenium.By;

public class PersonalDataPage extends BasePage {

    private static final String PAGE_PATH = "/dashboard/personal-settings";

    private static final By HEADING = By.cssSelector("h1.c-headline-section");
    private static final By NICKNAME_FIELD = By.cssSelector("form.js-personalSettings input[name='nickname']");
    // Read-only select showing the saved question (empty = none set yet)
    private static final By SAVED_SECURITY_QUESTION = By.name("securityQuestion");
    private static final By CHANGE_SECURITY_QUESTION_BUTTON = By.cssSelector("button.js-securityQuestionModalBtn");
    private static final By NEWSLETTER_STATUS =
            By.xpath("//table[@id='table-gdpr-status']//tr[td[1][normalize-space()='Newsletter']]/td[2]");
    private static final By CHANGE_NEWSLETTER_BUTTON = By.cssSelector("#table-gdpr-status .js-newsletterModalBtn");

    public PersonalDataPage waitUntilLoaded() {
        waits.urlContains(PAGE_PATH);
        waits.visible(HEADING);
        waits.visible(NEWSLETTER_STATUS);
        // Fields are filled in asynchronously; wait for real data
        waits.until(d -> !valueOf(NICKNAME_FIELD).isBlank());
        // Let pushed promo dialogs arrive and close them, so they cannot replace ours
        KnownPopups.settle(driver, ConfigReader.getSeconds("popup.quiet.period"), ConfigReader.getSeconds("timeout.explicit"));
        return this;
    }

    /** Reloads from the server to prove the change was really saved. */
    public PersonalDataPage reload() {
        driver.navigate().refresh();
        waits.pageLoaded();
        return waitUntilLoaded();
    }

    public boolean isDisplayed() {
        return currentUrl().contains(PAGE_PATH) && isDisplayed(HEADING);
    }

    public String heading() {
        return textOf(HEADING);
    }

    public String displayedNickname() {
        return valueOf(NICKNAME_FIELD);
    }

    public String savedSecurityQuestion() {
        return valueOf(SAVED_SECURITY_QUESTION);
    }

    public SecurityQuestionModal openSecurityQuestionDialog() {
        clickUntil(CHANGE_SECURITY_QUESTION_BUTTON, SecurityQuestionModal.isOpen());
        return new SecurityQuestionModal();
    }

    public ConsentStatus newsletterStatus() {
        return ConsentStatus.fromLabel(textOf(NEWSLETTER_STATUS));
    }

    public NewsletterConsentModal openNewsletterDialog() {
        clickUntil(CHANGE_NEWSLETTER_BUTTON, NewsletterConsentModal.isOpen());
        return new NewsletterConsentModal();
    }

    public void waitForNewsletterStatus(ConsentStatus expected) {
        waits.textToBe(NEWSLETTER_STATUS, expected.label());
    }
}
