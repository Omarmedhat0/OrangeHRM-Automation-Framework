package pages;

import config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilities.PageBase;

public class UserLoginPage extends PageBase {

    private final By loginTitle = By.xpath("//h5[normalize-space()='Login']");
    private final By usernameField = By.name("username");
    private final By passwordField = By.name("password");
    private final By loginButton = By.cssSelector("button[type='submit']");


    public UserLoginPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoginPageDisplayed() {
        return isElementVisible(loginTitle, timeout.toMillis());
    }

    public boolean isUsernameFieldAvailable() {
        return isElementVisible(usernameField, timeout.toMillis());
    }

    public boolean isPasswordFieldAvailable() {
        return isElementVisible(passwordField, timeout.toMillis());
    }

    public boolean isLoginButtonAvailable() {
        if (!isElementVisible(loginButton, timeout.toMillis())) {
            return false;
        }

        var button = findAnElement(loginButton);
        return button != null && button.isEnabled();
    }

    public void login(String username, String password) {
        type(usernameField, username);
        type(passwordField, password);
        clickonElement(loginButton);
    }

    public void loginWithConfiguredUser() {
        login(
                ConfigReader.getString("username"),
                ConfigReader.getString("password"));
    }


}
