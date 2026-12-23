package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import utilities.PageBase;

public class AddEmployeePage extends PageBase {

    private final By firstNameField = By.name("firstName");
    private final By middleNameField = By.name("middleName");
    private final By lastNameField = By.name("lastName");
    private final By employeeIdField = By.xpath(
            "//label[normalize-space()='Employee Id']/ancestor::div[contains(@class,'oxd-input-group')]//input");
    private final By saveButton = By.cssSelector("button[type='submit']");
    private final By successMessage = By.xpath(
            "//*[contains(normalize-space(), 'Successfully Saved') or normalize-space()='Success']");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public void createEmployee(String firstName, String middleName, String lastName) {
        type(firstNameField, firstName);
        type(middleNameField, middleName);
        type(lastNameField, lastName);
        clickonElement(saveButton);
    }

    public boolean isSuccessMessageDisplayed() {
        return isElementVisible(successMessage, timeout.toMillis());
    }

    public String getEmployeeId() {
        return getAttribute(employeeIdField, "value").trim();
    }

    public boolean isEmployeeIdGenerated() {
        return !getEmployeeId().isEmpty();
    }
}
