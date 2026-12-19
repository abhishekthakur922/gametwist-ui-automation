package com.gametwist.steps;

import com.gametwist.components.HeaderComponent;
import com.gametwist.context.TestContext;
import com.gametwist.pages.HomePage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.assertj.core.api.Assertions.assertThat;

/** Steps for visiting the site, logging in and logging out. */
public class AuthenticationSteps {

    private final TestContext context;

    public AuthenticationSteps(TestContext context) {
        this.context = context;
    }

    @Given("the GameTwist home page is open")
    public void theHomePageIsOpen() {
        HomePage homePage = new HomePage();
        assertThat(homePage.isOpen()).as("Home page URL").isTrue();
        assertThat(homePage.header().isLoggedOut()).as("Visitor sees Login and Register").isTrue();
    }

    @When("the player logs in with their credentials")
    public void thePlayerLogsIn() {
        new HeaderComponent().openLogin().loginAs(context.getPlayer());
    }

    @Then("the player is logged in")
    public void thePlayerIsLoggedIn() {
        assertThat(new HeaderComponent().loggedInPlayerName())
                .as("Player name in the header")
                .isEqualToIgnoringCase(context.getPlayer().nickname());
    }

    @When("the player logs out")
    public void thePlayerLogsOut() {
        new HeaderComponent().openUserMenu().logOut();
    }

    @Then("the player is logged out")
    public void thePlayerIsLoggedOut() {
        assertThat(new HeaderComponent().isLoggedOut())
                .as("Login and Register are shown again and the player name is gone")
                .isTrue();
        assertThat(new HomePage().isOpen()).as("Player is back on the home page").isTrue();
    }
}
