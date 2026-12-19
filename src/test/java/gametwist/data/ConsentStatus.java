package gametwist.data;

import java.util.Arrays;

public enum ConsentStatus {
    ACCEPTED("Accepted"),
    DECLINED("Declined");

    private final String label;

    ConsentStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public ConsentStatus toggled() {
        return this == ACCEPTED ? DECLINED : ACCEPTED;
    }

    public static ConsentStatus fromLabel(String text) {
        return Arrays.stream(values())
                .filter(status -> status.label.equalsIgnoreCase(text.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown consent status '" + text + "'"));
    }
}
