package gametwist.pages;

import gametwist.components.HeaderComponent;
import gametwist.config.ConfigReader;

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
