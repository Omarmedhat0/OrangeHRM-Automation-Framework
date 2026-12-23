# OrangeHRM Selenium Test Automation Framework

## Table of Contents

- [Overview](#overview)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Technologies and Dependencies](#technologies-and-dependencies)
- [Framework Architecture](#framework-architecture)
- [Configuration](#configuration)
- [Test Scenarios](#test-scenarios)
- [Test Groups and Dependencies](#test-groups-and-dependencies)
- [Screenshots and Failure Evidence](#screenshots-and-failure-evidence)
- [Running the Tests](#running-the-tests)
- [Allure Reporting](#allure-reporting)
- [Known Limitations](#known-limitations)
- [Strengths and Future Enhancements](#strengths-and-future-enhancements)

## Overview

This repository contains a Java-based Selenium WebDriver automation framework for the OrangeHRM demo application. TestNG is used for test lifecycle management, assertions, grouping, dependencies, and suite execution. Allure TestNG integration records test results and attachments.

The framework currently covers:

- Login page controls and successful login/dashboard verification.
- PIM navigation and employee search.
- Employee creation, search, update, persistence verification, and deletion.
- Leave request submission and lookup in My Leave.
- Automatic screenshots on test failure and checkpoint screenshots for important successful steps.

The tests use the configured application URL and credentials from `src/main/resources/config/config.properties`. Do not commit real credentials or production secrets to source control.

## Project Structure

Relevant project files and directories are organized as follows:

```text
Project/
├── pom.xml
├── TestNG.xml
├── TestNGWithLeave.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   ├── Components/Navigation.java
│   │   │   ├── config/ConfigReader.java
│   │   │   ├── pages/
│   │   │   │   ├── AddEmployeePage.java
│   │   │   │   ├── EmployeeDetailsPage.java
│   │   │   │   ├── LeavePage.java
│   │   │   │   ├── MainPage.java
│   │   │   │   ├── PIMPage.java
│   │   │   │   └── UserLoginPage.java
│   │   │   ├── runner/TestRunner.java
│   │   │   └── utilities/
│   │   │       ├── PageBase.java
│   │   │       ├── ScreenshotUtil.java
│   │   │       └── Waits.java
│   │   └── resources/config/config.properties
│   └── test/
│       └── java/
│           ├── Database/HelperQueries.java
│           └── tests/
│               ├── TestBase.java
│               ├── TestListener.java
│               └── TestScenarios/
│                   ├── AddAndEditEmployeeTest.java
│                   ├── EmployeeSearchTest.java
│                   ├── LeaveRequestTest.java
│                   └── UserLoginTest.java
├── Screenshots/       # PNG evidence written by ScreenshotUtil
├── target/            # Maven build output and Allure raw results
└── test-output/       # TestNG-generated reports when produced
```

The repository also contains IDE, Maven, driver, package, assessment, and generated-support directories. `target/`, `test-output/`, and `Screenshots/` are generated or runtime artifacts and should be treated accordingly.

## Prerequisites

- Java Development Kit 17 or newer. The Maven compiler is configured for Java 17; Java 25.0.2 was available in the inspected environment.
- Apache Maven. Maven 3.9.15 was available in the inspected environment.
- Google Chrome or another browser supported by the configured Selenium setup.
- Network access to the OrangeHRM demo URL unless the application URL is overridden.
- An Allure CLI installation is required for `allure serve`. The Maven Allure plugin is available for Maven-based report generation.

Verify the local tools with:

```powershell
java -version
mvn -version
```

Selenium creates the configured browser driver through the Selenium/WebDriver setup used by the project. Ensure the selected browser is installed and accessible on the test machine.

## Technologies and Dependencies

The main technologies configured in [pom.xml](./pom.xml) are:

| Technology | Version / role |
|---|---|
| Java | Compiler source and target 17 |
| Selenium Java | 4.41.0 |
| TestNG | 7.9.0 |
| Allure TestNG | 2.29.1 |
| Allure Maven plugin | 2.15.2 |
| Maven Surefire | 3.5.2 |
| Commons IO | 2.11.0, used for screenshot file copying |
| SLF4J | API and simple logger 2.0.17 |
| PostgreSQL JDBC | 42.7.3, used by the optional database helper |

## Framework Architecture

### Test lifecycle

[TestBase.java](./src/test/java/tests/TestBase.java) provides the shared browser and assertion lifecycle:

1. `@BeforeClass` creates a Chrome WebDriver, maximizes the window, opens the configured base URL, and initializes navigation and soft assertions.
2. The driver and `SoftAssert` are stored in `ThreadLocal` containers.
3. `@AfterClass` quits the browser and removes the thread-local values.

The scenario classes inherit this base and add their own `@BeforeMethod`, `@BeforeClass`, and `@AfterMethod` setup where required.

### Page Object Model

The `pages` package encapsulates page locators and browser actions. The scenario classes describe business workflows and assertions, while page classes expose operations such as login, navigation, employee creation, employee search, employee update, leave submission, and result verification.

[PageBase.java](./src/main/java/utilities/PageBase.java) centralizes common Selenium operations, including element lookup, explicit waits, clicks, typing, clearing fields, scrolling, alerts, frames, windows, and loader handling.

[Waits.java](./src/main/java/utilities/Waits.java) provides explicit wait helpers for visibility, invisibility, clickability, presence, alerts, fluent waits, and attribute values. The page objects use these waits instead of relying only on fixed delays.

[Navigation.java](./src/main/java/Components/Navigation.java) provides reusable navigation to application pages and tabs.

### Test execution entry points

[TestRunner.java](./src/main/java/runner/TestRunner.java) runs a TestNG suite file directly. It uses `TestNG.xml` by default and accepts a suite-file path as its first Java argument.

Maven uses Surefire. The POM has separate profiles for `suiteXmlFile` and `groups`; when a group is requested, the group profile overrides suite XML loading so group filtering is not accidentally broadened by a suite file.

## Configuration

[config.properties](./src/main/resources/config/config.properties) currently defines these configuration keys:

| Key | Purpose |
|---|---|
| `browser` | Browser selection; currently configured as Chrome |
| `baseUrl` | Application URL opened by `TestBase` |
| `timeoutSeconds` | General wait timeout |
| `sessionTimeoutMillisec` | Session-related timeout value |
| `sessionTimeoutMilliSecBuffer` | Session timeout buffer |
| `username` | Application login username |
| `password` | Application login password |
| `headless` | Headless execution setting |
| `environment` | Test environment name |

[ConfigReader.java](./src/main/java/config/ConfigReader.java) loads an external working-directory configuration first and then falls back to the classpath configuration. Java system properties take precedence over file values, so a value can be overridden without editing the file, for example:

```powershell
mvn test "-DbaseUrl=https://example.test/" "-Dusername=Admin"
```

Keep passwords and environment-specific secrets outside committed documentation. Use a local or CI-provided configuration override for shared environments.

## Test Scenarios

All current scenario classes are under [src/test/java/tests/TestScenarios](./src/test/java/tests/TestScenarios) and are registered with [TestListener.java](./src/test/java/tests/TestListener.java).

### Login: [`UserLoginTest.java`](./src/test/java/tests/TestScenarios/UserLoginTest.java)

| Test method | Group | Purpose |
|---|---|---|
| `verifyLoginPageElementsAreAvailable` | Smoke | Verifies that the login page, username field, password field, and login button are available. |
| `verifySuccessfulLoginDisplaysDashboardAndUserInformation` | Smoke | Logs in with configured credentials and verifies the user menu, dashboard, and logged-in user information. |

The successful login test captures the `successful_login_dashboard` checkpoint and logs out after the assertions.

### Employee search: [`EmployeeSearchTest.java`](./src/test/java/tests/TestScenarios/EmployeeSearchTest.java)

| Test method | Group | Purpose |
|---|---|---|
| `verifyUserCanNavigateToPIMFromSideBar` | Smoke | Logs in and verifies navigation from the sidebar to PIM and Employee List. |
| `verifyEmployeeCanBeSearchedUsingRandomFirstName` | Regression | Selects a first name from an available employee row, searches for it, and verifies the returned result data. |

The search test derives its employee name from the current table rather than using a permanently hard-coded employee name.

### Employee creation, update, and deletion: [`AddAndEditEmployeeTest.java`](./src/test/java/tests/TestScenarios/AddAndEditEmployeeTest.java)

| Test method | Group | Purpose |
|---|---|---|
| `verifyNewEmployeeIsCreatedAndPersisted` | Regression | Creates an employee with generated data, verifies the success message and generated employee ID, searches for the employee, and verifies the record. |
| `verifyEmployeeEditsPersistAfterSaveRefreshAndNavigation` | Regression | Depends on the creation test, updates the employee, verifies persistence after save/refresh/navigation, then deletes the test employee and verifies the delete result. |

The class generates employee data from a UUID-derived value. The update test uses `dependsOnMethods` because it requires the employee created by the first test. Checkpoint screenshots cover creation, search/result, and update.

### Leave request: [`LeaveRequestTest.java`](./src/test/java/tests/TestScenarios/LeaveRequestTest.java)

| Test method | Group | Purpose |
|---|---|---|
| `verifyLeaveRequestCanBeSubmittedAndLocated` | Regression | Selects an available leave type, calculates dates relative to the current date, submits the request, verifies the success notification, and locates the submitted request in My Leave. |

The test calculates the start date as tomorrow and the end date as the following day using `LocalDate`; it does not depend on permanently hard-coded dates. It captures submission and My Leave checkpoint screenshots.

## Test Groups and Dependencies

Current groups are:

- **Smoke**: login-page controls, successful login/dashboard, and PIM navigation.
- **Regression**: employee search, employee creation, employee update/delete, and leave request submission/lookup.

The employee update test depends on `verifyNewEmployeeIsCreatedAndPersisted`. If the creation test fails, TestNG may skip the dependent update test because the required employee data was not established.

The test classes also have `@Listeners(TestListener.class)`. This direct registration keeps failure screenshot capture active for direct class/method runs as well as suite runs.

## Screenshots and Failure Evidence

[ScreenshotUtil.java](./src/main/java/utilities/ScreenshotUtil.java) writes PNG screenshots into the project `Screenshots/` directory. Filenames contain the test/checkpoint name and a timestamp, for example:

```text
successful_login_dashboard_20261223_013017.png
employee_creation_success_20261223_013017.png
```

Successful checkpoint screenshots currently cover:

1. Successful login/dashboard.
2. Employee creation.
3. Employee search/result.
4. Employee update.
5. Leave request submission and the resulting My Leave listing.

[TestListener.java](./src/test/java/tests/TestListener.java) handles `onTestFailure`. When a WebDriver is available, it:

1. Captures a PNG through Selenium.
2. Attaches the image to Allure as `Failure screenshot`.
3. Saves a file in `Screenshots/` using the failed test name and timestamp.
4. Attaches the failure text to Allure as `Failure details` when a throwable is available.

The listener catches screenshot errors so an evidence failure does not hide the original test failure. Existing generated screenshots and Allure attachments are runtime artifacts; clean or archive them according to the team’s CI policy.

## Running the Tests

Run all tests discovered by Maven Surefire:

```powershell
mvn test
```

### Run a TestNG suite

The suite property must be quoted in PowerShell so Maven receives the complete `-Dname=value` argument:

```powershell
mvn test "-DsuiteXmlFile=TestNG.xml"
```

The project contains two suites:

- `TestNG.xml`: login, employee search/navigation, and employee creation/update/delete; it intentionally excludes Leave.
- `TestNGWithLeave.xml`: the same scenarios plus Leave.

Run the suite containing Leave with:

```powershell
mvn test "-DsuiteXmlFile=TestNGWithLeave.xml"
```

### Run one test class

```powershell
mvn test "-Dtest=UserLoginTest"
```

### Run one test method

```powershell
mvn test "-Dtest=UserLoginTest#verifySuccessfulLoginDisplaysDashboardAndUserInformation"
```

### Run by TestNG group

```powershell
mvn test "-Dgroups=Smoke"
mvn test "-Dgroups=Regression"
```

The POM’s group profile explicitly overrides suite XML loading. Therefore, group execution uses the `@Test(groups = ...)` annotations and does not execute tests merely because they are listed in a suite. This preserves support for class, method, suite, and group execution.

### Run with the Java TestNG runner

[TestRunner.java](./src/main/java/runner/TestRunner.java) defaults to `TestNG.xml` and accepts a different suite path as its first argument. It can be launched from the IDE after compiling the project, or from a classpath that includes the compiled project and its dependencies:

```text
runner.TestRunner
runner.TestRunner TestNGWithLeave.xml
```

Maven Surefire commands are the recommended command-line entry point because they resolve the project dependencies and produce the configured Allure results.

## Allure Reporting

Allure TestNG is configured in [pom.xml](./pom.xml). Surefire writes raw result files to:

```text
target/allure-results/
```

The raw results include test result JSON, container JSON, and attachment files. The inspected project currently contains both passed and broken result records. The repository does not require generated HTML files to be committed.

Serve an interactive report with the Allure CLI:

```powershell
allure serve target/allure-results
```

Generate a persistent report through the configured Maven plugin:

```powershell
mvn allure:report
```

Allure reports provide the test name, status, execution duration, failure information, and attached screenshots when the test listener successfully captures evidence. For a clean run, remove stale result files from `target/allure-results` before executing if the CI workflow does not clean the Maven target directory automatically.

## Known Limitations

- The Leave scenario depends on the selected OrangeHRM account having an available leave type and sufficient balance for the calculated dates. This is application data, not a deterministic local fixture, so the test can fail when the remote account’s leave state changes.
- Leave requests are submitted to the demo application and are not deleted by the scenario. Repeated executions can therefore change the account’s state and affect later runs.
- The current repository contains two suite files, but the suite without Leave and the suite with Leave have separate purposes. Use `TestNGWithLeave.xml` when the Leave scenario is required.
- The browser and remote demo application are external dependencies. Network outages, application downtime, session expiration, or changes to the OrangeHRM demo data can affect results.
- `HelperQueries.java` provides PostgreSQL helper methods, but the current scenario classes do not use it for cleanup or test-data setup.
- Failure screenshots are only possible when the test has a live WebDriver. Failures during early setup before driver creation may not have browser evidence.
- <img width="1365" height="621" alt="Screenshot 2026-12-23 002103" src="https://github.com/user-attachments/assets/01c4d05b-d9e0-44ab-bd74-a36ebd6847bd" />
<img width="1365" height="651" alt="Screenshot 2026-12-23 013722" src="https://github.com/user-attachments/assets/7c4b9e8a-bba0-4472-813b-a1dec0298c6d" />


## Strengths and Future Enhancements

### Current strengths

- Page Object Model separates UI details from scenario workflows.
- Shared explicit waits reduce timing-related interactions with loaders and dynamic elements.
- TestNG groups make Smoke and Regression execution selectable.
- TestNG XML suites provide repeatable scenario selection.
- UUID-derived employee data reduces collisions between employee workflow runs.
- Relative dates make the Leave scenario less dependent on calendar-specific hard-coded values.
- Direct listener registration supports failure evidence for suite and direct test execution.
- Allure attachments preserve failure screenshots and failure details with the test result.

### Potential enhancements

- Move credentials to CI secret variables or a secret manager and keep only safe defaults in local configuration.
- Add an isolated test-data strategy or API/database cleanup for employee and leave data.
- Add a reliable Leave balance precondition or a controlled test account fixture.
- Add browser and headless-mode parameterization through TestNG or Maven profiles.
- Add CI execution with automatic Maven cleanup, artifact retention, and published Allure reports.
- Add stronger cleanup hooks so employee data is removed even when an intermediate assertion fails.
- Add parallel-execution safeguards for shared application accounts and generated data.
