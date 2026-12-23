// Places the test listener in the tests package.
package tests;

// Imports Allure's runtime attachment API.
import io.qameta.allure.Allure;
// Imports an in-memory stream for attaching screenshot bytes to Allure.
import java.io.ByteArrayInputStream;
// Imports the Selenium output type used to obtain screenshot bytes.
import org.openqa.selenium.OutputType;
// Imports Selenium's browser driver interface.
import org.openqa.selenium.WebDriver;
// Imports the TestNG listener contract.
import org.testng.ITestListener;
// Imports the result object that describes a completed test.
import org.testng.ITestResult;
// Imports the utility that captures browser screenshots.
import utilities.ScreenshotUtil;

// Defines a listener that reacts to TestNG test events.
public class TestListener implements ITestListener {

    // Overrides the callback invoked when a test fails.
    @Override
    // Captures failure information and a screenshot for the failed test.
    public void onTestFailure(ITestResult result) {
        // Prints the failed test method name to the console.
        System.out.println("Test Failed: " + result.getName());

        // Retrieves the test class instance associated with the failed result.
        Object testClass = result.getInstance();
        // Retrieves the browser driver from the shared test base.
        WebDriver driver = ((TestBase) testClass).getDriver();

        // Checks that a browser driver is available before taking a screenshot.
        if (driver != null) {
            // Captures and attaches the failure screenshot to the current Allure test result.
            try {
                // Reads the current browser image as bytes for the Allure attachment.
                byte[] screenshot = ((org.openqa.selenium.TakesScreenshot) driver)
                        .getScreenshotAs(OutputType.BYTES);
                // Adds the screenshot to the Allure report as PNG evidence.
                Allure.addAttachment(
                        "Failure screenshot",
                        "image/png",
                        new ByteArrayInputStream(screenshot),
                        ".png");
                // Also saves the screenshot in the project's Screenshots directory.
                ScreenshotUtil.captureScreenshot(driver, result.getName());
            // Keeps screenshot problems from replacing the original test failure.
            } catch (RuntimeException screenshotException) {
                // Logs the screenshot failure while preserving the failed test result.
                System.out.println("Failed to attach failure screenshot: "
                        + screenshotException.getMessage());
            }
        }

        // Adds the thrown exception text as failure evidence when TestNG provides it.
        if (result.getThrowable() != null) {
            // Attaches the exception type and message to the Allure report.
            Allure.addAttachment(
                    "Failure details",
                    "text/plain",
                    result.getThrowable().toString());
        }
    }
}
