package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilities.PageBase;

public class MainPage  extends PageBase {
    private final By userDropdown = By.className("oxd-userdropdown-tab");
    private final By userDropdownName = By.className("oxd-userdropdown-name");
    private final By dashboardTitle = By.xpath("//h6[normalize-space()='Dashboard']");
    private final By pimTitle = By.xpath("//h6[normalize-space()='PIM']");
    private final By LogoutButton = By.xpath("//a[normalize-space()='Logout']");

    public MainPage(WebDriver driver) {
        super(driver);
    }

    public boolean isUserDropdownDisplayed() {
        return isElementVisible(userDropdown, timeout.toMillis());
    }

    public boolean isDashboardDisplayed() {
        return isElementVisible(dashboardTitle, timeout.toMillis());
    }

    public boolean isPIMPageDisplayed() {
        return isElementVisible(pimTitle, timeout.toMillis());
    }

    public String getLoggedInUserName() {
        return getText(userDropdownName).trim();
    }

    public boolean isLoggedInUserInformationDisplayed() {
        return isElementVisible(userDropdownName, timeout.toMillis())
                && !getLoggedInUserName().isBlank();
    }

    public void performLogout()
    {
        clickonElement(userDropdown);
        clickonElement(LogoutButton);

    }

}
