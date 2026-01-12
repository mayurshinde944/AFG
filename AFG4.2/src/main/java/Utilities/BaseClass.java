package Utilities;

import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

public class BaseClass {

    private static final Logger log =
            Logs.getLogger(BaseClass.class);

    private WebDriverFactory webDriverFactory =
            new WebDriverFactory();

    @Before
    public void launchSession() {

        System.out.println(">>> Website Testing Started<<<");

        String browser = AppProperties.getProperty("browser");
        String siteUrl = AppProperties.getProperty("siteUrl");

        WebDriver driver =
                webDriverFactory.createDriver(browser);

        DriverFactory.getInstance().setDriver(driver);

        driver.get(siteUrl);

        log.info("Browser launched and URL opened : {}", siteUrl);
    }

    @After
    public void clearSession(Scenario scenario) {

        System.out.println(">>> Website Testing Completed  <<<");

        WebDriver driver =
                DriverFactory.getInstance().getDriver();

        try {
            if (scenario.isFailed() && driver != null) {
                byte[] screenshot =
                        ((TakesScreenshot) driver)
                                .getScreenshotAs(OutputType.BYTES);

                scenario.attach(
                        screenshot,
                        "image/png",
                        scenario.getName()
                );
            }
        } finally {
            DriverFactory.getInstance().quitDriver();
        }
    }
}
