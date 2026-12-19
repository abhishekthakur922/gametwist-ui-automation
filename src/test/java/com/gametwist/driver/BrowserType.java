package com.gametwist.driver;

import java.util.Arrays;

/** Browsers supported by {@link DriverFactory}. */
public enum BrowserType {
    CHROME, FIREFOX, EDGE;

    public static BrowserType from(String name) {
        return Arrays.stream(values())
                .filter(type -> type.name().equalsIgnoreCase(name.trim()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unsupported browser '" + name + "'. Use one of: " + Arrays.toString(values())));
    }
}
