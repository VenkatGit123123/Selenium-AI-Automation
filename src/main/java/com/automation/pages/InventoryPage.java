package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class InventoryPage {
    private final WebDriver driver;
    private final By title = By.cssSelector("[data-test='title']");

    public InventoryPage(WebDriver driver) { this.driver = driver; }

    public boolean isDisplayed() {
        return new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(title)).isDisplayed();
    }

    public String getTitle() { return driver.findElement(title).getText(); }
}
