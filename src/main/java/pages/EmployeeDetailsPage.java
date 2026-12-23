package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilities.PageBase;

public class EmployeeDetailsPage extends PageBase {

    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By employeeIdField = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By saveButton = By.xpath("//button[normalize-space()='Save']");
    private final By successMessage = By.xpath(
            "//*[contains(normalize-space(), 'Successfully Saved') or normalize-space()='Success']");
    private final By loadingSpinner = By.className("oxd-loading-spinner-container");
    public EmployeeDetailsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isEmployeeRecordDisplayed(String firstName, String middleName, String lastName, String employeeId)
    {

        waitForValue(firstNameField, firstName); // wait until the form is loaded

        String currentFirstName  = getValue(firstNameField);
        String currentMiddleName = getValue(middleNameField);
        String currentLastName   = getValue(lastNameField);
        String currentEmployeeId = getValue(employeeIdField);

        return firstName.equals(currentFirstName)
                && middleName.equals(currentMiddleName)
                && lastName.equals(currentLastName)
                && employeeId.equals(currentEmployeeId);
    }

    public void clearEmployeeNname()
    {
        waitForVisibility(firstNameField);
        clearInput(firstNameField);
        clearInput(lastNameField);
    }

 public void updateEmployee(String firstName, String lastName) {
        type(firstNameField, firstName);
        type(lastNameField, lastName);
        clickonElement(saveButton);
    }

    public boolean isUpdateSuccessMessageDisplayed() {
        return isElementVisible(successMessage, timeout.toMillis());
    }

    public void refresh() {
        refreshPage();
    }
}
