package com.gametwist.components;

import com.gametwist.pages.BasePage;
import com.gametwist.pages.RegistrationPage;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** The site header: Login/Register buttons for visitors, player name and balance for logged-in players. */
public class HeaderComponent extends BasePage {

    private static final By LOGIN_BUTTON = By.xpath("//a[contains(@class,'c-btn--header')][normalize-space()='Login']");
    private static final By REGISTER_BUTTON = By.cssSelector("a.c-btn--header[href*='/registration']");
    private static final By PLAYER_BAR = By.cssSelector("a.c-bar-status");
    private static final By PLAYER_NAME = By.cssSelector("a.c-bar-status .c-bar-status__username");

    public LoginModal openLogin() {
        clickUntil(LOGIN_BUTTON, ExpectedConditions.visibilityOfElementLocated(LoginModal.USERNAME_INPUT));
        return new LoginModal();
    }

    public RegistrationPage openRegistration() {
        click(REGISTER_BUTTON);
        return new RegistrationPage().waitUntilLoaded();
    }

    public UserMenuComponent openUserMenu() {
        clickUntil(PLAYER_BAR, ExpectedConditions.visibilityOfElementLocated(UserMenuComponent.MENU));
        return new UserMenuComponent();
    }

    public String loggedInPlayerName() {
        return nonBlankTextOf(PLAYER_NAME);
    }

    /** Waits for the visitor header (Login and Register buttons) and confirms the player bar is gone. */
    public boolean isLoggedOut() {
        waits.visible(LOGIN_BUTTON);
        return isDisplayed(REGISTER_BUTTON) && !isDisplayed(PLAYER_BAR);
    }
}
