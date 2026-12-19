# GameTwist UI Automation

Automated UI tests for the [GameTwist](https://www.gametwist.com/en/) player journey, written in **Java 17, Selenium 4 and Cucumber 7** (JUnit 5).

## What is tested

The test walks through the full player journey on the live site:

1. Register a new player with all the required details
2. Log in with the new player
3. Open the user menu by clicking the player name (top right)
4. Open **Personal data**
5. Change the security question and save it
6. Change the newsletter consent and confirm it
7. Log out

Each step is checked. For example, the security question and newsletter changes are checked again after a page reload, to prove they were really saved.

A second scenario runs steps 2-7 with an existing account, so it can run headless without anyone watching.

## How to run

You need **JDK 17+**, **Maven 3.9+** and **Google Chrome**. The browser driver is downloaded automatically.

```bash
# Run all tests
mvn clean test

# Run only the main journey
mvn clean test -Dcucumber.filter.tags="@smoke"

# Run the existing-player journey headless
export EXISTING_PLAYER_USERNAME=<nickname>
export EXISTING_PLAYER_PASSWORD=<password>
mvn clean test -Dcucumber.filter.tags="@existing-player" -Dheadless=true
```

**Note:** registration is protected by Google reCAPTCHA, which the tests do not bypass. When the test reaches it, tick the box in the browser window and the test continues on its own.

After a run, open the report at `target/cucumber-reports/cucumber.html`.
