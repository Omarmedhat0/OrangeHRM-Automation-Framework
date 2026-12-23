// Places shared test infrastructure in the tests package.
package tests;

// Imports the configuration reader used to obtain the application URL.
import config.ConfigReader;
// Imports Selenium's browser driver interface.
import org.openqa.selenium.WebDriver;
// Imports the Chrome browser driver implementation.
import org.openqa.selenium.chrome.ChromeDriver;
// Imports the shared application navigation component.
import Components.Navigation;
// Imports the TestNG annotation used for cleanup after a class finishes.
import org.testng.annotations.AfterClass;
// Imports the TestNG annotation used for setup before a class starts.
import org.testng.annotations.BeforeClass;
// Imports TestNG's soft assertion implementation.
import org.testng.asserts.SoftAssert;

// Defines a reusable base class for all test classes.
public abstract class TestBase {

    // Stores one WebDriver instance per executing thread.
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    // Stores one SoftAssert instance per executing thread.
    private static final ThreadLocal<SoftAssert> SOFT_ASSERT = new ThreadLocal<>();
    // Exposes shared navigation to child test classes.
    protected Navigation navigation;

    // Returns the WebDriver assigned to the current thread.

    // Provides child tests with access to the current browser driver.
    protected WebDriver getDriver() {
        // Retrieves the thread-local WebDriver value.
        return DRIVER.get();
    }

    // Provides child tests with access to the current soft assertion object.
    protected SoftAssert getSoftAssert() {
        // Retrieves the thread-local SoftAssert value.
        return SOFT_ASSERT.get();
    }

    // Runs the shared setup before each test class, even if an earlier setup step fails.
    @BeforeClass(alwaysRun = true)
    // Creates the browser session and opens the configured application URL.
    public void setup() {

        // Creates a Chrome browser and stores it for the current thread.
        DRIVER.set(new ChromeDriver());
        // Creates a soft assertion object for the current thread.
        SOFT_ASSERT.set(new SoftAssert());

        // Maximizes the browser window for consistent page interaction.
        getDriver().manage().window().maximize();
        // Opens the application URL read from the test configuration.
        getDriver().get(ConfigReader.getString("baseUrl"));
        // Creates the navigation helper using the active browser driver.
        navigation = new Navigation(getDriver());
    }

    // Runs cleanup after each test class, even when tests fail.
    @AfterClass(alwaysRun = true)
    // Closes the browser and removes thread-local test resources.
    public void teardown() {

        // Starts a cleanup block that guarantees thread-local removal.
        try {
            // Checks that a browser driver exists before attempting to close it.
            if (getDriver() != null) {
                // Closes the browser and ends the WebDriver session.
                getDriver().quit();
            }
        // Ensures thread-local objects are removed after cleanup completes.
        } finally {
            // Removes the browser driver associated with the current thread.
            DRIVER.remove();
            // Removes the soft assertion object associated with the current thread.
            SOFT_ASSERT.remove();
        }
    }
}
