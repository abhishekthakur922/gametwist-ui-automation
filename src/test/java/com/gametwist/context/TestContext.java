package com.gametwist.context;

import com.gametwist.data.ConsentStatus;
import com.gametwist.data.Player;

/**
 * Scenario-scoped state shared between step definition classes.
 * <p>
 * PicoContainer creates one instance per scenario and injects it into every step class
 * that declares it in its constructor, so data never leaks between scenarios.
 */
public class TestContext {

    private Player player;
    private String expectedSecurityQuestion;
    private ConsentStatus expectedNewsletterStatus;

    public Player getPlayer() {
        if (player == null) {
            throw new IllegalStateException("No player in context: a registration or login step must run first");
        }
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public String getExpectedSecurityQuestion() {
        return expectedSecurityQuestion;
    }

    public void setExpectedSecurityQuestion(String expectedSecurityQuestion) {
        this.expectedSecurityQuestion = expectedSecurityQuestion;
    }

    public ConsentStatus getExpectedNewsletterStatus() {
        return expectedNewsletterStatus;
    }

    public void setExpectedNewsletterStatus(ConsentStatus expectedNewsletterStatus) {
        this.expectedNewsletterStatus = expectedNewsletterStatus;
    }
}
