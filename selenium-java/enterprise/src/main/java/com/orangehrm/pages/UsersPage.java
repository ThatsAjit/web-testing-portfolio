package com.orangehrm.pages;

import org.openqa.selenium.WebDriver;

/** Admin > User Management > Users (/web/index.php/admin/viewSystemUsers). */
public class UsersPage extends RecordListPage {

    public UsersPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public UsersPage waitForLoad() {
        super.waitForLoad();
        return this;
    }

    public UsersPage searchByUsername(String username) {
        filterAndSearch("Username", username);
        return this;
    }
}
