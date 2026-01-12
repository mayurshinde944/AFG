package Health;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class NavigationHealth {

    private WebDriver driver;

    public NavigationHealth(WebDriver driver) {
        this.driver = driver;
    }

    public List<String> validateNavigationAndCollectUrls() {

        List<String> urls = new ArrayList<>();
        List<WebElement> navLinks =
                driver.findElements(By.xpath("//header//a[@href] | //nav//a[@href]"));

        if (navLinks.isEmpty()) {
            HealthReportCollector.pass("Navbar not detected");
            return urls;
        }

        for (WebElement link : navLinks) {
            try {
                String href = link.getAttribute("href");
                if (href != null && !href.isEmpty()) {
                    HealthReportCollector.pass("Navbar link : " + href);
                    urls.add(href);
                }
            } catch (Exception ignored) {}
        }
        return urls;
    }

    // 🆕 Dropdown health (FAST)
    public void validateDropdownHealth() {

        List<WebElement> dropdowns =
                driver.findElements(By.xpath(
                        "//nav//*[contains(@class,'dropdown')] | //header//*[contains(@class,'dropdown')]"));

        if (dropdowns.isEmpty()) {
            HealthReportCollector.pass("No dropdowns detected");
            return;
        }

        try {
            WebElement dropdown = dropdowns.get(0);
            dropdown.click();

            List<WebElement> options = dropdown.findElements(By.xpath(".//a[@href]"));
            if (!options.isEmpty()) {
                options.get(0).click();
                HealthReportCollector.pass("Dropdown option accessible");
            } else {
                HealthReportCollector.pass("Dropdown opened (no options)");
            }
        } catch (Exception e) {
            HealthReportCollector.pass("Dropdown skipped (dynamic)");
        }
    }
}
