// Places login scenarios in the TestScenarios package.
package tests.TestScenarios;

// Imports the annotation used to run cleanup after each test method.
import org.testng.annotations.AfterMethod;
// Imports the annotation used to run setup before each test method.
import org.testng.annotations.BeforeMethod;
// Imports the listener annotation used for direct and suite test execution.
import org.testng.annotations.Listeners;
// Imports the annotation used to mark test methods.
import org.testng.annotations.Test;
// Imports the page object for the main application page.
import pages.MainPage;
// Imports the page object for login operations.
import pages.UserLoginPage;
// Imports the shared test base.
import tests.TestBase;
// Imports the failure listener used for automatic screenshots.
import tests.TestListener;
// Imports the utility used to capture successful checkpoint screenshots.
import utilities.ScreenshotUtil;

// Defines tests for login controls and successful authentication.
@Listeners(TestListener.class)
public class UserLoginTest extends TestBase {
    // Stores the login page object.
    UserLoginPage loginPage ;
    // Stores the main page object after login.
    MainPage mainPage ;
    // Runs login-page setup before each test method.
    @BeforeMethod(alwaysRun = true)
    // Creates the login page object for the current browser session.
    public void setUp()
    {
        // Initializes the login page object.
        loginPage = new UserLoginPage(getDriver());
    }


    // Describes the login control availability test in TestNG reports.
    @Test(
            description = "Verify that the login page and its required controls are available",
            groups = {"Smoke"})
    // Verifies that the login page and its required controls are visible and usable.
    public void verifyLoginPageElementsAreAvailable() {
        // Creates a local login page object for this test.
        UserLoginPage loginPage = new UserLoginPage(getDriver());

        // Verifies that the login page is displayed.
        getSoftAssert().assertTrue(
                // Checks login page visibility.
                loginPage.isLoginPageDisplayed(),
                // Describes the failure when the login page is missing.
                "Login page should be displayed");
        // Verifies that the username field is available.
        getSoftAssert().assertTrue(
                // Checks username field availability.
                loginPage.isUsernameFieldAvailable(),
                // Describes the failure when the username field is unavailable.
                "Username field should be available");
        // Verifies that the password field is available.
        getSoftAssert().assertTrue(
                // Checks password field availability.
                loginPage.isPasswordFieldAvailable(),
                // Describes the failure when the password field is unavailable.
                "Password field should be available");
        // Verifies that the login button is available and enabled.
        getSoftAssert().assertTrue(
                // Checks login button availability.
                loginPage.isLoginButtonAvailable(),
                // Describes the failure when the login button is unavailable.
                "Login button should be available and enabled");

        // Evaluates all soft assertions collected by this test.
        getSoftAssert().assertAll();
    }

    // Describes the successful login test in TestNG reports.
    @Test(
            description = "Verify that successful login displays the dashboard and logged-in user information",
            groups = {"Smoke"})
    // Verifies dashboard visibility and logged-in user information after authentication.
    public void verifySuccessfulLoginDisplaysDashboardAndUserInformation() {
        // Creates the main page object before logging in.
        mainPage = new MainPage(getDriver());
        // Logs in using the configured credentials.
        loginPage.loginWithConfiguredUser();


        // Verifies that the user dropdown is displayed after login.
        getSoftAssert().assertTrue(
                // Checks user dropdown visibility.
                mainPage.isUserDropdownDisplayed(),
                // Describes the failure when the user dropdown is missing.
                "User dropdown should be displayed after login");
        // Verifies that the dashboard is displayed after login.
        getSoftAssert().assertTrue(
                // Checks dashboard visibility.
                mainPage.isDashboardDisplayed(),
                // Describes the failure when the dashboard is missing.
                "Dashboard should be displayed after login");
        // Verifies that logged-in user information is displayed.
        getSoftAssert().assertTrue(
                // Checks the logged-in user information in the user menu.
                mainPage.isLoggedInUserInformationDisplayed(),
                // Describes the failure when user information is missing.
                "Logged-in user information should be displayed in the user dropdown");
        // Captures the successful login and dashboard checkpoint.
        ScreenshotUtil.captureScreenshot(getDriver(), "successful_login_dashboard");
        // Evaluates all soft assertions collected by this test.
        getSoftAssert().assertAll();
        // Logs out after the successful login checks finish.
        mainPage.performLogout();
    }
}
