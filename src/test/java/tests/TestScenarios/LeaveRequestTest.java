// Places this test class in the TestScenarios package.
package tests.TestScenarios;

// Imports the annotation used to run setup once before the test class.
import org.testng.annotations.BeforeClass;
// Imports the listener annotation used for direct and suite test execution.
import org.testng.annotations.Listeners;
// Imports the annotation used to mark a method as a TestNG test.
import org.testng.annotations.Test;
// Imports the page object that represents the Leave page.
import pages.LeavePage;
// Imports the page object used to log in to the application.
import pages.UserLoginPage;
// Imports the shared test base containing the driver, navigation, and assertions.
import tests.TestBase;
// Imports the failure listener used for automatic screenshots.
import tests.TestListener;
// Imports the utility used to capture successful checkpoint screenshots.
import utilities.ScreenshotUtil;

// Imports LocalDate for calculating dates relative to the current date.
import java.time.LocalDate;
// Imports DateTimeFormatter for converting dates into strings used by the UI.
import java.time.format.DateTimeFormatter;

// Declares the Leave request test class and inherits the shared test setup and utilities.
@Listeners(TestListener.class)
public class LeaveRequestTest extends TestBase {

    // Stores the Leave page object used by the test methods.
    private LeavePage leavePage;
    // Defines the date format used when entering and searching for leave dates.
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // Runs this setup method once before the tests in this class.
    @BeforeClass(alwaysRun = true)
    // Logs in and prepares the Leave page object for the test.
    public void setUpLeaveTest() {
        // Logs in with the credentials configured for the test environment.
        new UserLoginPage(getDriver()).loginWithConfiguredUser();
        // Creates the Leave page object using the current browser driver.
        leavePage = new LeavePage(getDriver());
    }

    // Describes the purpose of the test in TestNG reports.
    @Test(
            description = "Verify a leave request can be submitted and located afterwards",
            groups = {"Regression"})
    // Tests leave request submission and verifies that the request can be found later.
    public void verifyLeaveRequestCanBeSubmittedAndLocated() {
        // Calculates a start date for tomorrow instead of using a fixed date.
        LocalDate fromDate = LocalDate.now().plusDays(1);
        // Calculates an end date one day after the calculated start date.
        LocalDate toDate = fromDate.plusDays(1);
        // Converts the calculated start date to the format expected by the page object.
        String formattedFromDate = fromDate.format(dateFormatter);
        // Converts the calculated end date to the format expected by the page object.
        String formattedToDate = toDate.format(dateFormatter);

        // Opens the Leave section from the main navigation menu.
        navigation.navigateToPage("Leave");
        // Opens the Apply tab where a new leave request can be created.
        navigation.navigateToTab("Apply");

        // Checks that the Leave page is visible and records the result without stopping immediately.
        getSoftAssert().assertTrue(
                // Calls the page-object method that checks Leave page visibility.
                leavePage.isLeavePageDisplayed(),
                // Provides the failure message for this assertion.
                "Leave page should be displayed");

        // Selects an available leave type and stores its displayed name.
        String leaveType = leavePage.selectAvailableLeaveType();
        // Enters the calculated dates and submits the leave request.
        leavePage.submitLeaveRequest(formattedFromDate, formattedToDate);

        // Checks that the application displayed a successful submission notification.
        getSoftAssert().assertTrue(
                // Calls the page-object method that checks for the success notification.
                leavePage.isSuccessMessageDisplayed(),
                // Provides the failure message for this assertion.
                "Leave request success message should be displayed");
        // Captures the successful leave request submission checkpoint.
        ScreenshotUtil.captureScreenshot(getDriver(), "leave_request_success");

        // Opens the My Leave tab to locate the submitted request.
        navigation.navigateToTab("My Leave");

        // Checks that the submitted leave request appears in the leave list.
        getSoftAssert().assertTrue(
                // Searches for a row matching the selected leave type and calculated dates.
                leavePage.isSubmittedLeaveDisplayed(leaveType, formattedFromDate, formattedToDate),
                // Provides the failure message for this assertion.
                "The submitted leave request should be listed in My Leave");
        // Captures the final checkpoint showing the submitted leave request in My Leave.
        ScreenshotUtil.captureScreenshot(getDriver(), "leave_request_listed");


        // Evaluates all collected soft assertions and reports any failures.
        getSoftAssert().assertAll();
    }
}
