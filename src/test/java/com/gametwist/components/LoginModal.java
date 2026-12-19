package com.gametwist.components;

import com.gametwist.data.Player;
import com.gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** The "Login" dialog opened from the header. */
public class LoginModal extends BasePage {

    static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button.js-confirmLoginModal");
    private static final By ERROR_MESSAGE = By.xpath("//div[contains(@class,'c-form-errors__wrapper')][normalize-space()]");
    private static final By PAGE_ROOT = By.tagName("html");

    /**
     * Logs in and waits until the site has reloaded the page for the authenticated player.
     * The site reloads the whole page after a successful login, so we wait for the old
     * document to go stale; a wrong password shows an inline error instead.
     */
    public void loginAs(Player player) {
        type(USERNAME_INPUT, player.nickname());
        type(PASSWORD_INPUT, player.password());
        WebElement oldPage = driver.findElement(PAGE_ROOT);
        click(LOGIN_BUTTON);

        waits.until(ExpectedConditions.or(
                ExpectedConditions.stalenessOf(oldPage),
                ExpectedConditions.visibilityOfElementLocated(ERROR_MESSAGE)));
        if (isDisplayed(ERROR_MESSAGE)) {
            throw new IllegalStateException("Login rejected by the site: " + textOf(ERROR_MESSAGE));
        }
        waits.pageLoaded();
    }
}
