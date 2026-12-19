package gametwist.pages;

import gametwist.components.RecaptchaComponent;
import gametwist.data.Player;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.LocalDate;
import java.util.stream.Collectors;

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
    // Server-side validation messages, e.g. "This e-mail address will not be accepted."
    private static final By FORM_ERRORS = By.xpath("//form//*[contains(@class,'error')][normalize-space()]");

    public RegistrationPage waitUntilLoaded() {
        waits.urlContains(PAGE_PATH);
        waits.visible(EMAIL_INPUT);
        return this;
    }

    public void register(Player player) {
        type(EMAIL_INPUT, player.email());
        type(NICKNAME_INPUT, player.nickname());
        type(PASSWORD_INPUT, player.password());
        selectDateOfBirth(player.dateOfBirth());
        acceptTerms();
        new RecaptchaComponent().waitUntilSolved();
        click(SUBMIT_BUTTON);
        waits.until(ExpectedConditions.or(
                ExpectedConditions.urlContains(CONFIRMATION_PATH),
                ExpectedConditions.visibilityOfElementLocated(FORM_ERRORS)));
        if (!isRegistrationConfirmed()) {
            throw new IllegalStateException("Registration rejected by the site: " + visibleFormErrors());
        }
        waits.pageLoaded();
    }

    public boolean isRegistrationConfirmed() {
        return currentUrl().contains(CONFIRMATION_PATH);
    }

    /** The checkbox is transparent and its label contains links, so use a JavaScript click and verify it. */
    private void acceptTerms() {
        if (!waits.present(TERMS_CHECKBOX).isSelected()) {
            jsClick(TERMS_CHECKBOX);
        }
        waits.until(d -> d.findElement(TERMS_CHECKBOX).isSelected());
    }

    private String visibleFormErrors() {
        return driver.findElements(FORM_ERRORS).stream()
                .filter(WebElement::isDisplayed)
                .map(element -> element.getText().trim())
                .distinct()
                .collect(Collectors.joining(" | "));
    }

    private void selectDateOfBirth(LocalDate dateOfBirth) {
        selectByValue(BIRTH_DAY_SELECT, String.valueOf(dateOfBirth.getDayOfMonth()));
        selectByValue(BIRTH_MONTH_SELECT, String.valueOf(dateOfBirth.getMonthValue()));
        selectByValue(BIRTH_YEAR_SELECT, String.valueOf(dateOfBirth.getYear()));
    }
}
