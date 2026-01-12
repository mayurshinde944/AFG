package Utilities;

import org.openqa.selenium.WebDriver;

public final class DriverFactory {

    private static final DriverFactory INSTANCE = new DriverFactory();

    private ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    private DriverFactory() {
    }

    public static DriverFactory getInstance() {
        return INSTANCE;
    }

    public WebDriver getDriver() {
        return driver.get();
    }

    public void setDriver(WebDriver webDriver) {

        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }

        driver.set(webDriver);
    }

    public void quitDriver() {

        WebDriver webDriver = driver.get();

        if (webDriver != null) {
            webDriver.quit();
            driver.remove();
        }
    }
}
