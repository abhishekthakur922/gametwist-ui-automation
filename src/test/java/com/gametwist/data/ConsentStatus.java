package com.gametwist.data;

import java.util.Arrays;

/** Consent states shown in the "Newsletter" row of the Personal data GDPR table. */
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
