package com.gametwist.pages;

import com.gametwist.components.HeaderComponent;
import com.gametwist.config.ConfigReader;

/** The GameTwist landing page. */
public class HomePage extends BasePage {

    public HomePage open() {
        driver.get(ConfigReader.get("base.url"));
        waits.pageLoaded();
        return this;
    }

    public boolean isOpen() {
        return currentUrl().startsWith(ConfigReader.get("base.url"));
    }

    public HeaderComponent header() {
        return new HeaderComponent();
    }
}
