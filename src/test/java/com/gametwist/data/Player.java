package com.gametwist.data;

import java.time.LocalDate;

/**
 * A GameTwist player account.
 * <p>
 * {@code email} and {@code dateOfBirth} are only known for players created by
 * {@link PlayerFactory#newPlayer()}; they are {@code null} for a pre-existing account.
 */
public record Player(String nickname, String email, String password, LocalDate dateOfBirth) {

    /** Keeps the password out of logs and reports. */
    @Override
    public String toString() {
        return "Player[nickname=" + nickname + ", email=" + email + ", dateOfBirth=" + dateOfBirth + "]";
    }
}
