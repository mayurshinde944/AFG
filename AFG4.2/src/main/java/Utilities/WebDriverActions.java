package Utilities;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WebDriverActions {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    public WebDriverActions(WebDriver driver, long timeoutInSeconds) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));
        this.js = (JavascriptExecutor) driver;
    }

    /* ---------------- WAITS ---------------- */

    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /* ---------------- ACTIONS ---------------- */

    public void scrollIntoView(WebElement element) {
        js.executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'nearest'});",
                element
        );
    }

    public void highlight(WebElement element) {
        js.executeScript(
                "arguments[0].style.border='2px solid red';",
                element
        );
    }

    public void click(By locator) {
        WebElement element = waitForClickable(locator);
        scrollIntoView(element);
        element.click();
    }

    public void jsClick(By locator) {
        WebElement element = waitForClickable(locator);
        scrollIntoView(element);
        js.executeScript("arguments[0].click();", element);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
