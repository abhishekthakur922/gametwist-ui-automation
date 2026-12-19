package com.gametwist.components;

import com.gametwist.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

/** The "Change security question" dialog on the Personal data page. */
public class SecurityQuestionModal extends BasePage {

    private static final By QUESTION_SELECT = By.name("security-question");
    private static final By ANSWER_INPUT = By.name("security-answer");
    // Despite its name, this field asks for the player's CURRENT password to authorise the change
    private static final By PASSWORD_INPUT = By.name("new-password");
    private static final By SAVE_BUTTON = By.cssSelector(".c-modal button[type='submit']");
    private static final By SUCCESS_MESSAGE = By.cssSelector(".c-modal .c-message--success");
    private static final By CLOSE_BUTTON = By.cssSelector(".c-modal .c-btn--close a");
    private static final By MODAL = By.cssSelector(".c-modal");

    public static ExpectedCondition<WebElement> isOpen() {
        return ExpectedConditions.visibilityOfElementLocated(QUESTION_SELECT);
    }

    /** Option values of all real questions (the empty "Security question" placeholder is excluded). */
    public List<String> availableQuestions() {
        return select(QUESTION_SELECT).getOptions().stream()
                .map(option -> option.getDomProperty("value"))
                .filter(value -> value != null && !value.isBlank())
                .toList();
    }

    public String questionText(String questionValue) {
        return select(QUESTION_SELECT).getOptions().stream()
                .filter(option -> questionValue.equals(option.getDomProperty("value")))
                .map(WebElement::getText)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No security question with value " + questionValue));
    }

    /** Selects the question, enters answer and password, saves, and returns the confirmation message. */
    public String changeTo(String questionValue, String answer, String currentPassword) {
        selectByValue(QUESTION_SELECT, questionValue);
        type(ANSWER_INPUT, answer);
        type(PASSWORD_INPUT, currentPassword);
        click(SAVE_BUTTON);
        return textOf(SUCCESS_MESSAGE);
    }

    public void close() {
        click(CLOSE_BUTTON);
        waits.invisible(MODAL);
    }
}
