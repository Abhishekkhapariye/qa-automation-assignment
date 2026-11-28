package org.example.domainname.tests;

import org.example.domainname.config.PlaywrightTest;
import org.example.domainname.data.TestUsers;
import org.example.domainname.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends PlaywrightTest {
    @Test(groups = {"smoke", "regression"})
    public void standardUserCanLogIn() {
        LoginPage login = new LoginPage(page);
        login.open();
        login.login(TestUsers.STANDARD_USERNAME, TestUsers.PASSWORD);

        Assert.assertTrue(page.url().contains("inventory.html"), "Expected inventory page after login");
        Assert.assertEquals(page.locator("[data-test='title']").textContent(), "Products");
    }

    @Test(groups = {"regression"})
    public void lockedOutUserCannotLogIn() {
        LoginPage login = new LoginPage(page);
        login.open();
        login.login(TestUsers.LOCKED_OUT_USERNAME, TestUsers.PASSWORD);

        Assert.assertTrue(login.error().textContent().contains("Sorry, this user has been locked out"),
                "Expected locked-out error message");
    }
}
