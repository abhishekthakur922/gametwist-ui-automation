package com.gametwist.driver;

import org.openqa.selenium.WebDriver;

/**
 * Holds one {@link WebDriver} per thread.
 * <p>
 * A {@link ThreadLocal} means each thread (each parallel scenario) gets its own browser,
 * so the framework is ready for parallel execution without code changes.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void startDriver() {
        if (DRIVER.get() == null) {
            DRIVER.set(DriverFactory.createDriver());
        }
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver has not been started for this thread");
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                // Always remove, otherwise thread pools would leak a dead driver into the next test
                DRIVER.remove();
            }
        }
    }
}
