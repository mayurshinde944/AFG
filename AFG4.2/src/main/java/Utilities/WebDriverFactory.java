package Utilities;

import java.time.Duration;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;

import io.github.bonigarcia.wdm.WebDriverManager;

public class WebDriverFactory {

    private static final Logger log =
            Logs.getLogger(WebDriverFactory.class);

    public WebDriver createDriver(String browserName) {

        WebDriver driver = null;

        try {

            if (browserName == null || browserName.trim().isEmpty()) {
                browserName = "chrome";
            }

            browserName = browserName.trim().toLowerCase();

            switch (browserName) {

                case "chrome":
                    WebDriverManager.chromedriver().setup();

                    ChromeOptions chromeOptions = new ChromeOptions();
                    chromeOptions.addArguments(
                            "--incognito",
                            "--disable-notifications",
                            "--start-maximized"
                    );

                    driver = new ChromeDriver(chromeOptions);
                    break;

                case "firefox":
                    WebDriverManager.firefoxdriver().setup();

                    FirefoxOptions firefoxOptions = new FirefoxOptions();
                    firefoxOptions.addArguments("-private");

                    driver = new FirefoxDriver(firefoxOptions);
                    break;

                case "safari":
                    driver = new SafariDriver();
                    break;

                default:
                    throw new RuntimeException(
                            "Unsupported browser : " + browserName
                    );
            }

            driver.manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(30));

            log.info("WebDriver started successfully : {}", browserName);

        } catch (Exception e) {
            log.error("Failed to start WebDriver : " + browserName, e);
            throw e;
        }

        return driver;
    }
}
