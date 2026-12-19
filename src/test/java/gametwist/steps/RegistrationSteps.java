package gametwist.steps;

import gametwist.components.HeaderComponent;
import gametwist.context.TestContext;
import gametwist.data.Player;
import gametwist.data.PlayerFactory;
import gametwist.pages.RegistrationPage;
import io.cucumber.java.en.Given;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

public class RegistrationSteps {

    private static final Logger LOG = LoggerFactory.getLogger(RegistrationSteps.class);

    private final TestContext context;

    public RegistrationSteps(TestContext context) {
        this.context = context;
    }

    @Given("a new player has registered with all required details")
    public void aNewPlayerHasRegistered() {
        Player player = PlayerFactory.newPlayer();
        context.setPlayer(player);
        LOG.info("Registering {}", player);

        HeaderComponent header = new HeaderComponent();
        RegistrationPage registrationPage = header.openRegistration();
        registrationPage.register(player);

        assertThat(registrationPage.isRegistrationConfirmed()).as("Registration confirmation page").isTrue();
        assertThat(header.loggedInPlayerName()).as("New player is signed in").isEqualToIgnoringCase(player.nickname());

        // The site signs new players in automatically; log out so the login step is real
        header.openUserMenu().logOut();
        assertThat(header.isLoggedOut()).as("Auto-login session ended").isTrue();
    }

    @Given("an existing player account")
    public void anExistingPlayerAccount() {
        Player player = PlayerFactory.existingPlayer();
        context.setPlayer(player);
        LOG.info("Using existing {}", player);
    }
}
