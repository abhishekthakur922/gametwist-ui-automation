package gametwist.components;

import gametwist.data.Player;
import gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class LoginModal extends BasePage {

    static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button.js-confirmLoginModal");
    private static final By ERROR_MESSAGE = By.xpath("//div[contains(@class,'c-form-errors__wrapper')][normalize-space()]");
    private static final By PAGE_ROOT = By.tagName("html");

    /** The site reloads the whole page after login, so wait for the old page to go stale. */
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
