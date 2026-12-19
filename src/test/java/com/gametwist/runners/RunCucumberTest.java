package com.gametwist.runners;

import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Entry point for Maven Surefire and the IDE.
 * <p>
 * Runs every feature in the {@code features} package ({@code src/test/resources/features}) with the Cucumber engine.
 * Glue, plugins and other options live in {@code junit-platform.properties}; tags can be
 * filtered at runtime with {@code -Dcucumber.filter.tags="@smoke"}.
 */
@Suite
@IncludeEngines("cucumber")
@SelectPackages("features")
public class RunCucumberTest {
}
