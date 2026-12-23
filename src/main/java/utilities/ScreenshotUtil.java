// Places screenshot helpers in the utilities package.
package utilities;


// Imports Selenium's screenshot output type.
import org.openqa.selenium.OutputType;
// Imports the Selenium interface required to take screenshots.
import org.openqa.selenium.TakesScreenshot;
// Imports Selenium's browser driver interface.
import org.openqa.selenium.WebDriver;
// Imports file operations used to save screenshots.
import java.io.File;
// Imports the exception raised when a screenshot cannot be copied.
import java.io.IOException;
// Imports the formatter used to create timestamped filenames.
import java.text.SimpleDateFormat;
// Imports the current date and time type.
import java.util.Date;
// Imports Apache Commons file-copy support.
import org.apache.commons.io.FileUtils;

// Provides reusable browser screenshot functionality.
public class ScreenshotUtil {

    // Captures a screenshot and returns the path where it was saved.
    public static String captureScreenshot(WebDriver driver, String testName) {
        // Creates a timestamp so screenshots from different failures have unique names.
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        // Builds a filename from the failed test name and timestamp.
        String fileName = testName + "_" + timestamp + ".png";
        // Builds the path under the project's Screenshots directory.
        String path = System.getProperty("user.dir") + "/Screenshots/" + fileName;

        // Takes the screenshot from the supplied WebDriver as a file.
        File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        // Handles copying the temporary screenshot to its final location.
        try {
            // Saves the screenshot file in the configured path.
            FileUtils.copyFile(srcFile, new File(path));
            // Prints the saved screenshot path for troubleshooting.
            System.out.println("Screenshot saved at: " + path);
        // Handles file-copy failures without hiding the original test result.
        } catch (IOException e) {
            // Prints the reason the screenshot could not be saved.
            System.out.println("Failed to capture screenshot: " + e.getMessage());
        }
        // Returns the expected screenshot path to the caller.
        return path;
    }
}
