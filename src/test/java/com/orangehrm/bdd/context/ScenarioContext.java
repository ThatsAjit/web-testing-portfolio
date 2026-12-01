package com.orangehrm.bdd.context;

import com.orangehrm.pages.AddEmployeePage;
import com.orangehrm.pages.AppPage;
import com.orangehrm.pages.EmployeeListPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.PersonalDetailsPage;
import com.orangehrm.pages.UsersPage;
import org.openqa.selenium.WebDriver;

/**
 * State shared between step classes within one scenario. Cucumber's PicoContainer creates a fresh
 * instance per scenario and injects it into every step/hook class that declares it in its constructor.
 */
public class ScenarioContext {

    private WebDriver driver;
    private LoginPage login;
    private AppPage app;
    private EmployeeListPage employees;
    private AddEmployeePage addEmployee;
    private PersonalDetailsPage personalDetails;
    private UsersPage users;

    /** The employee created in this scenario, if any. */
    private String newEmployeeId;
    private String newFirstName;
    private String newLastName;

    public WebDriver driver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public LoginPage login() {
        return require(login, "The login page is not open.");
    }

    public void setLogin(LoginPage login) {
        this.login = login;
    }

    /** Whatever signed-in page is current (dashboard, list, form). */
    public AppPage app() {
        return require(app, "Not signed in.");
    }

    public void setApp(AppPage app) {
        this.app = app;
    }

    public EmployeeListPage employees() {
        return require(employees, "The employee list is not open.");
    }

    public void setEmployees(EmployeeListPage employees) {
        this.employees = employees;
        this.app = employees;
    }

    public AddEmployeePage addEmployee() {
        return require(addEmployee, "The add employee form is not open.");
    }

    public void setAddEmployee(AddEmployeePage addEmployee) {
        this.addEmployee = addEmployee;
        this.app = addEmployee;
    }

    public PersonalDetailsPage personalDetails() {
        return require(personalDetails, "No personal details page is open.");
    }

    public void setPersonalDetails(PersonalDetailsPage personalDetails) {
        this.personalDetails = personalDetails;
        this.app = personalDetails;
    }

    public UsersPage users() {
        return require(users, "The system users list is not open.");
    }

    public void setUsers(UsersPage users) {
        this.users = users;
        this.app = users;
    }

    public String newEmployeeId() {
        return require(newEmployeeId, "No employee has been added in this scenario.");
    }

    public String newFirstName() {
        return newFirstName;
    }

    public String newLastName() {
        return newLastName;
    }

    public void rememberNewEmployee(String id, String firstName, String lastName) {
        this.newEmployeeId = id;
        this.newFirstName = firstName;
        this.newLastName = lastName;
    }

    private static <T> T require(T value, String message) {
        if (value == null) {
            throw new IllegalStateException(message);
        }
        return value;
    }
}
