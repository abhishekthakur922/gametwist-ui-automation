package com.gametwist.data;

import com.gametwist.config.ConfigReader;
import net.datafaker.Faker;
import org.opentest4j.TestAbortedException;

import java.util.Locale;

/**
 * Builds valid, unique players for every test run.
 * <p>
 * Rules taken from the live registration form:
 * <ul>
 *     <li>nickname: 3-13 characters; we use letters and digits only, starting with a letter</li>
 *     <li>password: at least 10 characters with at least one number or special character</li>
 *     <li>date of birth: player must be 18+ (the year list stops at the current year minus 18)</li>
 * </ul>
 */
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

    /**
     * The pre-registered player for the {@code @existing-player} scenario.
     * Aborts (skips) the scenario when no credentials were supplied, instead of failing it.
     */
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

    /**
     * Unique e-mail for a new player. Disposable domains (mailinator.com, yopmail.com) are rejected by the site.
     * <ul>
     *     <li>{@code test.email.base=me@gmail.com} (optional): plus-addressing, "me+qa123@gmail.com",
     *     so confirmation e-mails reach a mailbox the tester owns</li>
     *     <li>otherwise {@code test.email.domain}: "qa123@gmail.com", a random, almost certainly unused address</li>
     * </ul>
     */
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

    /** "qa" + base-36 timestamp + 2 random characters, e.g. "qamjc4x9k2a7" (12 characters). */
    private static String uniqueNickname() {
        String nickname = "qa" + Long.toString(System.currentTimeMillis(), 36) + FAKER.regexify("[a-z0-9]{2}");
        return nickname.substring(0, Math.min(nickname.length(), MAX_NICKNAME_LENGTH));
    }
}
