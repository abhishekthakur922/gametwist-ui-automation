package gametwist.components;

import gametwist.pages.BasePage;
import gametwist.pages.PersonalDataPage;
import org.openqa.selenium.By;

public class UserMenuComponent extends BasePage {

    static final By MENU = By.cssSelector(".c-sidemenu .c-sidemenu__menu");
    private static final By GREETING = By.xpath("//div[contains(@class,'c-sidemenu')]//span[starts-with(normalize-space(),'Hello')]");

    public String greeting() {
        return nonBlankTextOf(GREETING);
    }

    public PersonalDataPage openPersonalData() {
        click(menuItem("Personal data"));
        return new PersonalDataPage().waitUntilLoaded();
    }

    public void logOut() {
        click(menuItem("Log out"));
        waits.pageLoaded();
    }

    /** Menu entries have no id or data attributes, so the visible label is the only stable hook. */
    private static By menuItem(String label) {
        return By.xpath("//div[contains(@class,'c-sidemenu__menu')]//a[normalize-space()='" + label + "']");
    }
}
