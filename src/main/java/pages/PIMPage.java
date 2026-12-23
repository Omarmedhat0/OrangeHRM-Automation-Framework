package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utilities.PageBase;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class PIMPage extends PageBase {

    // Locates the employee table.
    private final By employeeTable = By.cssSelector(".oxd-table[role='table']");
    // Locates the table header cells.
    private final By employeeColumnHeaders = By.cssSelector("[role='columnheader']");
    // Locates all employee rows in the table body.
    private final By employeeRows = By.cssSelector(".oxd-table-body [role='row']");
    // Locates all cells inside an employee row.
    private final By employeeCells = By.cssSelector("[role='cell']");
    // Locates the employee-name search input.
    private final By employeeNameSearchField = By.cssSelector("input[placeholder='Type for hints...']");
    // Locates the search button.
    private final By searchButton = By.cssSelector("button[type='submit']");
    private final By deleteConfirmationButton = By.cssSelector(
            ".oxd-dialog-container-default button.oxd-button--label-danger");
    private final By successMessage = By.xpath(
            "//*[contains(normalize-space(), 'Successfully Saved') or normalize-space()='Success']");
    private final By noRecordsFoundMessage = By.xpath("//span[normalize-space()='No Records Found']");

    // Creates the PIM page object.
    public PIMPage(WebDriver driver) {
        // Passes the browser driver to the shared page base.
        super(driver);
    }


    // Returns the first name from a random employee in the First (& Middle) Name column.
    public String getRandomEmployeeFirstName() {
        // Waits for the employee rows after navigating to the Employee List page.
        if (!isElementPresence(employeeRows, timeout.toMillis())) {
            return "";
        }

        // Gets the employee table from the page.
        List<WebElement> tables = findAllElements(employeeTable);
        // Stops safely when the table is not available.
        if (tables.isEmpty()) {
            return "";
        }

        // Uses the first matching employee table.
        WebElement table = tables.get(0);
        // Gets all column headers from the table.
        List<WebElement> headers = table.findElements(employeeColumnHeaders);
        // Stores the target column position; -1 means it was not found.
        int nameColumnIndex = -1;

        // Checks every header to find First (& Middle) Name.
        for (int index = 0; index < headers.size(); index++) {
            // Compares the visible header text with the target column name.
            if (headers.get(index).getText().trim().startsWith("First (& Middle) Name")) {
                // Converts the zero-based header index to the CSS one-based position.
                nameColumnIndex = index + 1;
                // Stops searching after finding the target column.
                break;
            }
        }

        // Stops safely when the target column is not found.
        if (nameColumnIndex == -1) {
            return "";
        }

        // Gets every employee cell from the identified name column.
        List<WebElement> nameCells = table.findElements(By.cssSelector(
                // Builds a selector using the discovered column position.
                ".oxd-table-body [role='row'] [role='cell']:nth-child(" + nameColumnIndex + ")"));
        // Stops safely when the column has no employee names.
        if (nameCells.isEmpty()) {
            return "";
        }

        // Selects one employee name cell randomly.
        WebElement nameCell = nameCells.get(ThreadLocalRandom.current().nextInt(nameCells.size()));
        // Scrolls the selected cell into view using PageBase.
        scrollToElement(nameCell);

        // Reads the name and removes leading, trailing, and repeated spaces.
        String name = nameCell.getText().trim().replaceAll("\\s+", " ");
        // Returns only the first word of the employee name.
        return name.isEmpty() ? "" : name.split(" ")[0];
    }

    // Searches for an employee using the supplied first name.
    public void searchEmployeeByFirstName(String firstName) {
        // Enters the first name into the search field.
        type(employeeNameSearchField, firstName);
        // Submits the employee search.
        clickonElement(searchButton);
    }

    // Checks whether the search results contain the supplied first name.
    public boolean isEmployeeSearchResultDisplayed(String firstName) {
        return waitForAllElementsToContainText(employeeRows, firstName);
    }

    // Checks that the search returned at least one employee row.
    public boolean areSearchResultsDisplayed() {
        return waitForAtLeastOneElement(employeeRows);
    }

    // Checks that every result row contains the basic employee information.
    public boolean isEmployeeInformationDisplayedCorrectly() {
        return waitForRowsToHaveRequiredCells(employeeRows, employeeCells, 3, 1, 2);
    }

    // Opens the employee record that matches the supplied first name.
    public void openEmployeeRecord(String firstName) {
        for (WebElement row : findAllElements(employeeRows)) {
            if (row.getText().contains(firstName)) {
                clickonElement(row);
                return;
            }
        }

        throw new IllegalStateException("Employee record was not found: " + firstName);
    }

    public void editButtonEmployeeByFirstName(String firstName) {
        waitForAllElementsToContainText(employeeRows, firstName);

        for (WebElement row : findAllElements(employeeRows)) {
            if (row.getText().contains(firstName)) {
                By editButton = By.xpath(".//button[.//i[contains(@class,'bi-pencil-fill')]]");
                row.findElement(editButton).click();
                return;
            }
        }

        throw new IllegalStateException("Employee record was not found for editing: " + firstName);
    }

    public void deleteButtonEmployeeByFirstName(String firstName) {
        waitForVisibility(employeeRows);
        for (WebElement row : findAllElements(employeeRows)) {
            if (row.getText().contains(firstName)) {
                By deleteButton = By.xpath(".//button[.//i[contains(@class,'bi-trash')]]");
                row.findElement(deleteButton).click();
                clickonElement(deleteConfirmationButton);
                return;
            }
        }

        throw new IllegalStateException("Employee record was not found for deletion: " + firstName);
    }

    public boolean isDeleteSuccessMessageDisplayed() {
        return isElementVisible(successMessage, timeout.toMillis());
    }

    public boolean isNoRecordsFoundMessageDisplayed() {
        return isElementVisible(noRecordsFoundMessage, timeout.toMillis());
    }
}
