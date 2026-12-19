package com.gametwist.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Captures browser screenshots for reports and debugging. */
public final class ScreenshotUtils {

    private static final Logger LOG = LoggerFactory.getLogger(ScreenshotUtils.class);
    private static final Path SCREENSHOT_DIR = Paths.get("target", "screenshots");

    private ScreenshotUtils() {
    }

    /**
     * Takes a PNG screenshot, saves a copy under {@code target/screenshots} and returns the bytes
     * so they can also be embedded in the Cucumber report.
     */
    public static byte[] capture(WebDriver driver, String name) {
        byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Path file = SCREENSHOT_DIR.resolve(sanitize(name) + "_" + System.currentTimeMillis() + ".png");
        try {
            Files.createDirectories(SCREENSHOT_DIR);
            Files.write(file, png);
            LOG.info("Screenshot saved to {}", file.toAbsolutePath());
        } catch (IOException e) {
            // The report attachment is what matters; a failed file copy must not hide the real failure
            LOG.warn("Could not save screenshot to {}", file, e);
        }
        return png;
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^a-zA-Z0-9-_]", "_");
    }
}
