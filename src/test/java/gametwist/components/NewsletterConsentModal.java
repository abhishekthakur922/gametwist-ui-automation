package gametwist.components;

import gametwist.data.ConsentStatus;
import gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class NewsletterConsentModal extends BasePage {

    private static final By SUBSCRIBE_BUTTON = modalButton("Great");
    private static final By UNSUBSCRIBE_BUTTON = modalButton("Unsubscribe");

    public static ExpectedCondition<Boolean> isOpen() {
        return ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(SUBSCRIBE_BUTTON),
                ExpectedConditions.visibilityOfElementLocated(UNSUBSCRIBE_BUTTON));
    }

    /** The button is "Great" (subscribe) or "Unsubscribe", depending on the current state. */
    public void confirm(ConsentStatus target) {
        By button = target == ConsentStatus.ACCEPTED ? SUBSCRIBE_BUTTON : UNSUBSCRIBE_BUTTON;
        click(button);
        waits.invisible(button);
    }

    private static By modalButton(String label) {
        return By.xpath("//div[contains(@class,'c-modal')]//button[normalize-space()='" + label + "']");
    }
}
