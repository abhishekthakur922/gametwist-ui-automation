package gametwist.data;

import gametwist.config.ConfigReader;
import net.datafaker.Faker;
import org.opentest4j.TestAbortedException;

import java.util.Locale;

/** Unique players that pass the site's rules: nickname 3-13 characters, password 10+ with a digit, age 18+. */
public final class PlayerFactory {

    private static final Faker FAKER = new Faker(Locale.ENGLISH);
    private static final int MAX_NICKNAME_LENGTH = 13;

    private PlayerFactory() {
    }

    public static Player newPlayer() {
        String nickname = uniqueNickname();
        return new Player(
                nickname,
                uniqueEmail(nickname),
                FAKER.regexify("[A-Z][a-z]{6}[0-9]{4}"),
                FAKER.timeAndDate().birthday(19, 70));
    }

    /** Skips (not fails) the scenario when no credentials are set. */
    public static Player existingPlayer() {
        String nickname = ConfigReader.getOrEmpty("existing.player.username");
        String password = ConfigReader.getOrEmpty("existing.player.password");
        if (nickname.isEmpty() || password.isEmpty()) {
            throw new TestAbortedException("Existing player credentials not set. Provide EXISTING_PLAYER_USERNAME "
                    + "and EXISTING_PLAYER_PASSWORD (or -Dexisting.player.username / -Dexisting.player.password).");
        }
        return new Player(nickname, null, password, null);
    }

    public static String securityAnswer() {
        return FAKER.name().firstName();
    }

    /** The site rejects disposable domains, so use a random address or plus-addressing on test.email.base. */
    private static String uniqueEmail(String nickname) {
        String base = ConfigReader.getOrEmpty("test.email.base");
        if (base.isEmpty()) {
            return nickname + "@" + ConfigReader.get("test.email.domain");
        }
        int at = base.indexOf('@');
        if (at < 1) {
            throw new IllegalStateException("test.email.base must be an e-mail address, e.g. you@gmail.com. Found: '" + base + "'");
        }
        return base.substring(0, at) + "+" + nickname + base.substring(at);
    }

    private static String uniqueNickname() {
        String nickname = "qa" + Long.toString(System.currentTimeMillis(), 36) + FAKER.regexify("[a-z0-9]{2}");
        return nickname.substring(0, Math.min(nickname.length(), MAX_NICKNAME_LENGTH));
    }
}
