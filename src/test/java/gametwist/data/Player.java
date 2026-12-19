package gametwist.data;

import java.time.LocalDate;

/** email and dateOfBirth are null for a pre-existing account. */
public record Player(String nickname, String email, String password, LocalDate dateOfBirth) {

    /** Keeps the password out of logs and reports. */
    @Override
    public String toString() {
        return "Player[nickname=" + nickname + ", email=" + email + ", dateOfBirth=" + dateOfBirth + "]";
    }
}
