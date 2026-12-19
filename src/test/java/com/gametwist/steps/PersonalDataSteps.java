package com.gametwist.steps;

import com.gametwist.components.BonusRewardModal;
import com.gametwist.components.HeaderComponent;
import com.gametwist.components.SecurityQuestionModal;
import com.gametwist.components.UserMenuComponent;
import com.gametwist.context.TestContext;
import com.gametwist.data.ConsentStatus;
import com.gametwist.data.PlayerFactory;
import com.gametwist.pages.PersonalDataPage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps for the user menu and the Personal data page (security question and newsletter consent). */
public class PersonalDataSteps {

    private static final Logger LOG = LoggerFactory.getLogger(PersonalDataSteps.class);
    private static final String SECURITY_QUESTION_CHANGED = "The security question and answer have been changed.";

    private final TestContext context;

    public PersonalDataSteps(TestContext context) {
        this.context = context;
    }

    @When("the player opens the user menu")
    public void thePlayerOpensTheUserMenu() {
        UserMenuComponent userMenu = new HeaderComponent().openUserMenu();
        assertThat(userMenu.greeting())
                .as("User menu greets the logged-in player")
                .containsIgnoringCase(context.getPlayer().nickname());
    }

    @When("the player opens Personal data from the user menu")
    public void thePlayerOpensPersonalData() {
        new UserMenuComponent().openPersonalData();
    }

    @Then("the personal data page shows the player's details")
    public void thePersonalDataPageShowsThePlayersDetails() {
        PersonalDataPage page = new PersonalDataPage();
        assertThat(page.isDisplayed()).as("Personal data page is displayed").isTrue();
        assertThat(page.heading()).isEqualTo("Personal settings");
        assertThat(page.displayedNickname()).isEqualToIgnoringCase(context.getPlayer().nickname());
    }

    @When("the player changes the security question")
    public void thePlayerChangesTheSecurityQuestion() {
        PersonalDataPage page = new PersonalDataPage();
        String currentQuestion = page.savedSecurityQuestion();

        SecurityQuestionModal dialog = page.openSecurityQuestionDialog();
        List<String> otherQuestions = dialog.availableQuestions().stream()
                .filter(question -> !question.equals(currentQuestion))
                .toList();
        assertThat(otherQuestions).as("Questions different from the current one").isNotEmpty();

        String newQuestion = otherQuestions.get(ThreadLocalRandom.current().nextInt(otherQuestions.size()));
        LOG.info("Changing security question from '{}' to '{}' ({})",
                currentQuestion, newQuestion, dialog.questionText(newQuestion));
        String confirmation = dialog.changeTo(newQuestion, PlayerFactory.securityAnswer(), context.getPlayer().password());

        assertThat(confirmation).as("Save confirmation").isEqualTo(SECURITY_QUESTION_CHANGED);
        dialog.close();
        context.setExpectedSecurityQuestion(newQuestion);
    }

    @Then("the new security question is saved")
    public void theNewSecurityQuestionIsSaved() {
        PersonalDataPage page = new PersonalDataPage().reload();
        assertThat(page.savedSecurityQuestion())
                .as("Security question after page reload")
                .isEqualTo(context.getExpectedSecurityQuestion());
    }

    @When("the player changes the newsletter consent and confirms it")
    public void thePlayerChangesTheNewsletterConsent() {
        PersonalDataPage page = new PersonalDataPage();
        ConsentStatus target = page.newsletterStatus().toggled();
        LOG.info("Changing newsletter consent to {}", target);

        page.openNewsletterDialog().confirm(target);
        page.waitForNewsletterStatus(target);
        new BonusRewardModal().collectIfPresent();
        context.setExpectedNewsletterStatus(target);
    }

    @Then("the new newsletter consent is saved")
    public void theNewNewsletterConsentIsSaved() {
        PersonalDataPage page = new PersonalDataPage().reload();
        assertThat(page.newsletterStatus())
                .as("Newsletter consent after page reload")
                .isEqualTo(context.getExpectedNewsletterStatus());
    }
}
