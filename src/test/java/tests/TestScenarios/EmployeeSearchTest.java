// Places employee search scenarios in the TestScenarios package.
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
// Imports the page object for the PIM page.
import pages.PIMPage;
// Imports the page object for login operations.
import pages.UserLoginPage;
// Imports the shared test base.
import tests.TestBase;
// Imports the failure listener used for automatic screenshots.
import tests.TestListener;

// Defines tests for PIM navigation and employee searching.
@Listeners(TestListener.class)
public class EmployeeSearchTest extends TestBase {

    // Stores the main page object used for login-state checks and logout.
    private MainPage mainPage;
    // Stores the PIM page object used by the search scenarios.
    private PIMPage pimPage ;

    // Runs login setup before every test method.
    @BeforeMethod(alwaysRun = true)
    // Logs in the configured user and prepares the main page object.
    public void setUp() {
        // Creates the login page object using the active browser driver.
        UserLoginPage loginPage = new UserLoginPage(getDriver());
        // Logs in with the credentials from the test configuration.
        loginPage.loginWithConfiguredUser();
        // Creates the main page object after login.
        mainPage = new MainPage(getDriver());
    }

    // Runs cleanup after every test method.
    @AfterMethod(alwaysRun = true)
    // Logs out when the application still shows a logged-in user.
    public void tearDown() {
        // Checks that the main page exists and the user menu is visible.
        if (mainPage != null && mainPage.isUserDropdownDisplayed()) {
            // Logs the user out of the application.
            mainPage.performLogout();
        }
    }

    // Describes the PIM navigation test in TestNG reports.
    @Test(
            description = "Verify that a logged-in user can navigate to PIM from the sidebar",
            groups = {"Smoke"})
    // Verifies that the logged-in user can open the PIM employee list.
    public void verifyUserCanNavigateToPIMFromSideBar() {
        // Opens the PIM section from the sidebar.
        navigation.navigateToPage("PIM");
        // Creates the PIM page object.
        pimPage = new PIMPage(getDriver());
        // Opens the Employee List tab.
        navigation.navigateToTab("Employee List");

        // Verifies that the PIM page is displayed.
        getSoftAssert().assertTrue(
                // Calls the page-object visibility check.
                mainPage.isPIMPageDisplayed(),
                // Describes the failure if the PIM page is not visible.
                "PIM page should be displayed after sidebar navigation");
        // Evaluates the soft assertion collected by the test.
        getSoftAssert().assertAll();
    }

    // Describes the employee search test in TestNG reports.
    @Test(
            description = "Verify that an employee can be searched using a random first name",
            groups = {"Regression"})
    // Selects an employee name from the page and verifies search results.
    public void verifyEmployeeCanBeSearchedUsingRandomFirstName() {
        // Opens the PIM section.
        navigation.navigateToPage("PIM");
        // Opens the Employee List tab.
        navigation.navigateToTab("Employee List");
        // Creates the PIM page object.
        pimPage = new PIMPage(getDriver());

        // Retrieves a first name from an available employee row.
        String randomFirstName = pimPage.getRandomEmployeeFirstName();
        // Verifies that an employee name was available.
        getSoftAssert().assertFalse(
                // Checks that the returned name is not blank.
                randomFirstName.isBlank(),
                // Describes the failure when no valid employee name is found.
                "At least one employee with a valid first name should be available");

        // Continues the search checks only when a valid name was found.
        if (!randomFirstName.isBlank()) {
            // Searches the employee list using the selected first name.
            pimPage.searchEmployeeByFirstName(randomFirstName);
            // Verifies that search results are displayed.
            getSoftAssert().assertTrue(
                    // Checks whether at least one search result row exists.
                    pimPage.areSearchResultsDisplayed(),
                    // Describes the failure when no rows are returned.
                    "Search results should be displayed");
            // Verifies that returned rows contain the searched name.
            getSoftAssert().assertTrue(
                    // Checks the employee name in the search results.
                    pimPage.isEmployeeSearchResultDisplayed(randomFirstName),
                    // Describes the failure when the result name does not match.
                    "Every returned employee should match the searched first name");
            // Verifies that the returned employee data has the expected cells.
            getSoftAssert().assertTrue(
                    // Checks the required employee information in every result row.
                    pimPage.isEmployeeInformationDisplayedCorrectly(),
                    // Describes the failure when result information is incomplete.
                    "Employee information should be displayed correctly for every result");
        }

        // Evaluates all soft assertions collected by this test.
        getSoftAssert().assertAll();
    }
}
