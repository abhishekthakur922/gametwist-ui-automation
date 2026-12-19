package com.gametwist.steps;

import com.gametwist.components.HeaderComponent;
import com.gametwist.context.TestContext;
import com.gametwist.data.Player;
import com.gametwist.data.PlayerFactory;
import com.gametwist.pages.RegistrationPage;
import io.cucumber.java.en.Given;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps that provide the player for a scenario: a freshly registered one or a pre-existing one. */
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

        // The site signs a new player in automatically. End that session so the journey
        // can verify a real login with the registered credentials.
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
