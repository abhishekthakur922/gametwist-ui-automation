package gametwist.context;

import gametwist.data.ConsentStatus;
import gametwist.data.Player;

/** State shared between step classes. PicoContainer creates a new one for every scenario. */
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
