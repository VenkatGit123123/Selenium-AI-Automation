package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.config.ConfigReader;
import com.automation.pages.InventoryPage;
import com.automation.pages.LoginPage;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Epic("Sauce Demo")
    @Feature("Authentication")
    @Story("Valid credentials")
    @Severity(SeverityLevel.CRITICAL)
    @Description("A standard user can sign in and view the product inventory.")
    @Test(groups = "login", description = "Verify valid credentials open the inventory page")
    public void validLoginShouldShowInventory() {
        Allure.label("browser", ConfigReader.getBrowser());
        Allure.label("testEnvironment", ConfigReader.getEnvironment());
        Allure.label("parentSuite", "Sauce Demo");
        Allure.label("suite", "Authentication");
        LoginPage loginPage = new LoginPage(driver);
        Allure.step("Submit valid credentials", () -> loginPage.login(
            ConfigReader.getUsername(), ConfigReader.getPassword()));
        InventoryPage inventoryPage = new InventoryPage(driver);

        Allure.step("Verify the inventory page is displayed", () ->
            Assert.assertTrue(inventoryPage.isDisplayed(), "Inventory page should be displayed"));
        Allure.step("Verify the inventory page title", () ->
            Assert.assertEquals(inventoryPage.getTitle(), "Products"));
    }

    @Epic("Sauce Demo")
    @Feature("Authentication")
    @Story("Invalid credentials")
    @Severity(SeverityLevel.NORMAL)
    @Description("Invalid credentials are rejected with an authentication error.")
    @Test(groups = "login", description = "Verify invalid credentials show an error")
    public void invalidLoginShouldShowError() {
        Allure.label("browser", ConfigReader.getBrowser());
        Allure.label("testEnvironment", ConfigReader.getEnvironment());
        Allure.label("parentSuite", "Sauce Demo");
        Allure.label("suite", "Authentication");
        LoginPage loginPage = new LoginPage(driver);
        Allure.step("Submit invalid credentials", () -> {
            loginPage.enterUsername("invalid_user");
            loginPage.enterPassword("invalid_password");
            loginPage.clickLogin();
        });

        Allure.step("Verify the authentication error", () ->
                Assert.assertTrue(loginPage.getErrorMessage().contains("Username and password do not match")));
    }
}
