package com.orangehrm.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** PIM > Employee List (/web/index.php/pim/viewEmployeeList). */
public class EmployeeListPage extends RecordListPage {

    private static final By ADD = By.xpath("//button[normalize-space()='Add']");

    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public EmployeeListPage waitForLoad() {
        super.waitForLoad();
        return this;
    }

    public EmployeeListPage searchByEmployeeId(String employeeId) {
        filterAndSearch("Employee Id", employeeId);
        return this;
    }

    public AddEmployeePage clickAdd() {
        click(ADD);
        return new AddEmployeePage(driver).waitForLoad();
    }
}
