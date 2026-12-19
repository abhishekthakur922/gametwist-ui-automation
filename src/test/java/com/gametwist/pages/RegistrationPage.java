package com.gametwist.pages;

import com.gametwist.components.RecaptchaComponent;
import com.gametwist.data.Player;
import org.openqa.selenium.By;

import java.time.LocalDate;

/** The registration form at /en/registration/. */
public class RegistrationPage extends BasePage {

    private static final String PAGE_PATH = "/registration";
    private static final String CONFIRMATION_PATH = "/registration/confirmation";

    private static final By EMAIL_INPUT = By.name("email");
    private static final By NICKNAME_INPUT = By.name("nickname");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By BIRTH_DAY_SELECT = By.name("day");
    private static final By BIRTH_MONTH_SELECT = By.name("month");
    private static final By BIRTH_YEAR_SELECT = By.name("year");
    private static final By TERMS_CHECKBOX = By.id("termsAccept");
    private static final By SUBMIT_BUTTON = By.xpath("//form//button[@type='submit'][normalize-space()='Begin adventure']");

    public RegistrationPage waitUntilLoaded() {
        waits.urlContains(PAGE_PATH);
        waits.visible(EMAIL_INPUT);
        return this;
    }

    /** Fills every field of the form, accepts the terms, waits for the CAPTCHA and submits. */
    public void register(Player player) {
        type(EMAIL_INPUT, player.email());
        type(NICKNAME_INPUT, player.nickname());
        type(PASSWORD_INPUT, player.password());
        selectDateOfBirth(player.dateOfBirth());
        check(TERMS_CHECKBOX);
        new RecaptchaComponent().waitUntilSolved();
        click(SUBMIT_BUTTON);
        waits.urlContains(CONFIRMATION_PATH);
        waits.pageLoaded();
    }

    public boolean isRegistrationConfirmed() {
        return currentUrl().contains(CONFIRMATION_PATH);
    }

    /** The option values are plain numbers: day 1-31, month 1-12, four-digit year. */
    private void selectDateOfBirth(LocalDate dateOfBirth) {
        selectByValue(BIRTH_DAY_SELECT, String.valueOf(dateOfBirth.getDayOfMonth()));
        selectByValue(BIRTH_MONTH_SELECT, String.valueOf(dateOfBirth.getMonthValue()));
        selectByValue(BIRTH_YEAR_SELECT, String.valueOf(dateOfBirth.getYear()));
    }
}
