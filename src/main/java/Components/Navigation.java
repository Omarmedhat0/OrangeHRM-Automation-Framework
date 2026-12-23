package Components;

import org.openqa.selenium.WebDriver;
import utilities.PageBase;

/**
 * Shared application navigation exposed to tests and page workflows.
 */
public final class Navigation extends PageBase {

    public Navigation(WebDriver driver) {
        super(driver);
    }

    @Override
    public void navigateToPage(String menuName) {
        super.navigateToPage(menuName);
    }

    @Override
    public void navigateToTab(String tabName) {
        super.navigateToTab(tabName);
    }
}
