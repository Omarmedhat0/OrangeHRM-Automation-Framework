package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.PageBase;

import java.util.List;

public class LeavePage extends PageBase {

    private final By leavePageTitle = By.xpath("//h6[normalize-space()='Leave']");
    private final By leaveTypeDropdown = By.xpath(
            "//label[normalize-space()='Leave Type']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]"
                    + "//div[contains(@class,'oxd-select-text')]");
    private final By firstLeaveTypeOption =
            By.xpath("(//div[@role='listbox']//div[@role='option'])[2]");
    private final By fromDateInput = By.xpath(
            "//label[normalize-space()='From Date']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By toDateInput = By.xpath(
            "//label[normalize-space()='To Date']"
                    + "/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By applyButton = By.xpath("//button[normalize-space()='Apply']");
    private final By successMessage = By.xpath(
            "//*[contains(normalize-space(), 'Successfully Applied')"
                    + " or contains(normalize-space(), 'Successfully Saved')"
                    + " or normalize-space()='Success']");
    private final By leaveRows = By.cssSelector(".oxd-table-body [role='row']");

    public LeavePage(WebDriver driver) {
        super(driver);
    }

    public boolean isLeavePageDisplayed() {
        return isElementVisible(leavePageTitle, timeout.toMillis());
    }

    /** Selects the first visible leave type offered by the application. */
    public String selectAvailableLeaveType() {
        clickonElement(leaveTypeDropdown);

        WebElement option = clickonElement(firstLeaveTypeOption);

        String leaveType = option.getText().trim();
        option.click();
        return leaveType;
    }

    public void enterLeaveDates(String fromDate, String toDate) {
        type(fromDateInput, fromDate);
        type(toDateInput, toDate);
    }

    public void submitLeaveRequest(String fromDate, String toDate) {
        enterLeaveDates(fromDate, toDate);
        clickonElement(applyButton);
    }

    public boolean isSuccessMessageDisplayed() {
        return isElementVisible(successMessage, timeout.toMillis());
    }

    public boolean isSubmittedLeaveDisplayed(String leaveType, String fromDate, String toDate) {
        if (!isElementPresence(leaveRows, timeout.toMillis())) {
            return false;
        }

        List<WebElement> rows = findAllElements(leaveRows);
        for (WebElement row : rows) {
            String rowText = row.getText();
            if (rowText.contains(leaveType)
                    && rowText.contains(fromDate)
                    && rowText.contains(toDate)) {
                return true;
            }
        }

        return false;
    }
}
