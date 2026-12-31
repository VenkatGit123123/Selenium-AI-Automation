package com.automation.tests;

import com.automation.base.DriverFactory;
import com.automation.config.ConfigReader;
import io.qameta.allure.Allure;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.safari.SafariDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class CrossSiteSmokeTest {
    private static final String INTERNET_BASE = "https://the-internet.herokuapp.com";
    private static final String TESTPAGES_BASE = "https://testpages.eviltester.com";
    private static final String DEMOQA_BASE = "https://demoqa.com";
    private static final Object SAFARI_LOCK = new Object();
    private static final ThreadLocal<WebDriver> THREAD_DRIVER = new ThreadLocal<>();
    private static final Set<WebDriver> ACTIVE_DRIVERS = ConcurrentHashMap.newKeySet();
    private static WebDriver safariDriver;

    @AfterClass(alwaysRun = true)
    public void closeBrowser() {
        for (WebDriver driver : ACTIVE_DRIVERS) {
            driver.quit();
        }
        ACTIVE_DRIVERS.clear();
        THREAD_DRIVER.remove();
    }

    @DataProvider(name = "practicePages", parallel = true)
    public Object[][] practicePages() {
        String[] internetPaths = {
                "/abtest", "/accessibility_issues", "/add_remove_elements/", "/geolocation",
                "/shadowdom_advanced", "/autocomplete", "/broken_images", "/challenging_dom",
                "/checkboxes", "/custom_dropdown", "/date_pickers", "/disappearing_elements",
                "/drag_and_drop", "/dropdown", "/dynamic_content", "/dynamic_controls",
                "/dynamic_loading/1", "/entry_ad", "/exit_intent", "/download", "/upload",
                "/floating_menu", "/forgot_password", "/login", "/form_validation", "/frames",
                "/horizontal_slider", "/hovers", "/infinite_scroll", "/inputs", "/jqueryui/menu",
                "/javascript_alerts", "/key_presses", "/large", "/large_form", "/multiple_dropdown",
                "/windows", "/locale", "/notification_message", "/radio_buttons", "/readonly",
                "/redirector", "/responsive", "/spa", "/svg", "/shadowdom", "/status_codes/200",
                "/tables", "/typos", "/virtual_list"
        };
        String[] testPagesPaths = {
                "/", "/pages/", "/pages/basics/", "/pages/input-elements/", "/pages/forms/",
                "/pages/css/", "/pages/navigation/", "/pages/embedded-pages/", "/pages/files/",
                "/pages/storage/", "/pages/interaction/", "/pages/mobile/", "/pages/errors/",
                "/pages/auth/", "/pages/web-components/", "/apps/", "/apps/triangle/",
                "/apps/7-char-val/", "/apps/basiccart/", "/apps/button-calculator/",
                "/apps/canvas-draw/", "/apps/canvas-scribble/", "/apps/client-server-form-validation/",
                "/apps/html-table-generator/", "/apps/grammar-data-gen/", "/apps/countdown-timer/",
                "/apps/server-side-calculator/", "/apps/calculator-api/", "/apps/text-transformer/",
                "/apps/simulated-login/", "/apps/numbers-to-text/", "/apps/note-taker/",
                "/apps/e-primer/", "/apps/simple-todo-list/", "/fun-and-games/"
        };
        String[] demoQaPaths = {
                "/elements", "/text-box", "/checkbox", "/radio-button", "/webtables", "/buttons",
                "/links", "/broken", "/upload-download", "/dynamic-properties", "/forms",
                "/automation-practice-form", "/alertsWindows", "/alerts", "/widgets"
        };

        List<Object[]> cases = new ArrayList<>(100);
        addCases(cases, "The Internet", INTERNET_BASE, "the-internet.herokuapp.com", internetPaths);
        addCases(cases, "TestPages", TESTPAGES_BASE, "testpages.eviltester.com", testPagesPaths);
        addCases(cases, "DemoQA", DEMOQA_BASE, "demoqa.com", demoQaPaths);
        return cases.toArray(Object[][]::new);
    }

    private void addCases(List<Object[]> cases, String site, String baseUrl, String host, String[] paths) {
        for (String path : paths) {
            cases.add(new Object[]{site, path, baseUrl + path, host});
        }
    }

    @Epic("Cross-site browser testing")
    @Feature("Practice site availability")
    @Severity(SeverityLevel.NORMAL)
    @Test(groups = "cross-site", dataProvider = "practicePages",
            description = "Open a practice page and verify its content renders")
    public void practicePageShouldRender(String site, String pagePath, String url, String expectedHost) {
        String pageName = site + " " + pagePath;
        Allure.label("browser", ConfigReader.getBrowser());
        Allure.label("testEnvironment", ConfigReader.getEnvironment());
        Allure.label("parentSuite", "Cross-site browser checks");
        Allure.label("suite", site);
        Allure.label("subSuite", pagePath);
        if ("safari".equalsIgnoreCase(ConfigReader.getBrowser())) {
            synchronized (SAFARI_LOCK) {
                verifyPage(pageName, url, expectedHost, getSafariDriver());
            }
            return;
        }

        verifyPage(pageName, url, expectedHost, getDriver());
    }

    private void verifyPage(String pageName, String url, String expectedHost, WebDriver driver) {
        Allure.step("Open " + pageName, () -> driver.get(url));
        Allure.step("Verify the expected website", () ->
            Assert.assertTrue(driver.getCurrentUrl().contains(expectedHost),
                pageName + " should remain on the expected site"));
        Allure.step("Verify the page title", () ->
            Assert.assertFalse(driver.getTitle().isBlank(),
                pageName + " should have a document title"));
        Allure.step("Verify visible page content", () ->
            Assert.assertFalse(driver.findElement(By.tagName("body")).getText().isBlank(),
                pageName + " should render visible page content"));
    }

    private WebDriver getSafariDriver() {
        if (safariDriver == null) {
            safariDriver = new SafariDriver();
            safariDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            ACTIVE_DRIVERS.add(safariDriver);
        }
        return safariDriver;
    }

    private WebDriver getDriver() {
        WebDriver driver = THREAD_DRIVER.get();
        if (driver == null) {
            driver = DriverFactory.createDriver();
            driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
            THREAD_DRIVER.set(driver);
            ACTIVE_DRIVERS.add(driver);
        }
        return driver;
    }
}
