package com.poly.sof309.ui.tests;

import static org.testng.Assert.assertTrue;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.poly.sof309.ui.pages.LoginPage;

public class TestNgLoginTest extends TestNgBaseTest {

    @Test(groups = "smoke")
    public void testLoginFormDisplay() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);

        assertTrue(loginPage.isUsernameInputDisplayed(),
                "The username field should be visible on the login page.");
    }

    @DataProvider(name = "loginAccounts")
    public Object[][] loginAccounts() {
        return new Object[][] {
            {"admin", "123456", true},
            {"admin", "wrongPass", false},
            {"errorUser", "123456", false}
        };
    }

    @Test(
            dataProvider = "loginAccounts",
            groups = {"smoke", "regression"},
            dependsOnMethods = "testLoginFormDisplay")
    public void testLoginWithAccounts(String username, String password, boolean shouldSucceed) {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(baseUrl);
        loginPage.login(username, password);

        if (shouldSucceed) {
            assertTrue(loginPage.waitForUrlContains("product"),
                    "Valid credentials should redirect to the product page.");
        } else {
            assertTrue(loginPage.isErrorMessageDisplayed(),
                    "Invalid credentials should display an error message.");
        }
    }
}
