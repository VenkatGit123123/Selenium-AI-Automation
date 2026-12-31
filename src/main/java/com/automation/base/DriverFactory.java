package com.automation.base;

import com.automation.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;

public final class DriverFactory {
    private DriverFactory() {}

    public static WebDriver createDriver() {
        String browser = ConfigReader.getBrowser().toLowerCase();
        boolean headless = ConfigReader.isHeadless();

        switch (browser) {
            case "firefox":
                String firefoxDriver = System.getenv("GECKODRIVER");
                if (firefoxDriver != null && !firefoxDriver.isBlank()) {
                    System.setProperty("webdriver.gecko.driver", firefoxDriver);
                } else {
                    WebDriverManager.firefoxdriver().setup();
                }
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("-headless");
                return new FirefoxDriver(firefoxOptions);
            case "edge":
                String edgeDriver = System.getenv("EDGEDRIVER");
                if (edgeDriver != null && !edgeDriver.isBlank()) {
                    System.setProperty("webdriver.edge.driver", edgeDriver);
                }
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new");
                edgeOptions.addArguments("--window-size=1920,1080", "--disable-notifications");
                return new EdgeDriver(edgeOptions);
            case "safari":
                return new SafariDriver(new SafariOptions());
            case "chrome":
            default:
                String chromeDriver = System.getenv("CHROMEDRIVER");
                if (chromeDriver == null || chromeDriver.isBlank()) {
                    WebDriverManager.chromedriver().setup();
                } else {
                    System.setProperty("webdriver.chrome.driver", chromeDriver);
                }
                ChromeOptions chromeOptions = new ChromeOptions();
                String chromeBinary = System.getenv("CHROME_BIN");
                if (chromeBinary != null && !chromeBinary.isBlank()) {
                    chromeOptions.setBinary(chromeBinary);
                }
                if (headless) chromeOptions.addArguments("--headless=new");
                chromeOptions.addArguments("--window-size=1920,1080", "--disable-notifications", "--no-sandbox");
                return new ChromeDriver(chromeOptions);
        }
    }
}
