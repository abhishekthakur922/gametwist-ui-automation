package com.gametwist.components;

import com.gametwist.data.ConsentStatus;
import com.gametwist.pages.BasePage;
import org.openqa.selenium.By;

/**
 * The newsletter confirmation dialog ("Stay updated &amp; get rewards").
 * For an unsubscribed player it offers "Great" (subscribe); for a subscribed one, "Unsubscribe".
 */
public class NewsletterConsentModal extends BasePage {

    private static final By SUBSCRIBE_BUTTON = modalButton("Great");
    private static final By UNSUBSCRIBE_BUTTON = modalButton("Unsubscribe");

    /** Confirms the dialog so that the newsletter consent ends up in the requested state. */
    public void confirm(ConsentStatus target) {
        By button = target == ConsentStatus.ACCEPTED ? SUBSCRIBE_BUTTON : UNSUBSCRIBE_BUTTON;
        click(button);
        waits.invisible(button);
    }

    private static By modalButton(String label) {
        return By.xpath("//div[contains(@class,'c-modal')]//button[normalize-space()='" + label + "']");
    }
}
