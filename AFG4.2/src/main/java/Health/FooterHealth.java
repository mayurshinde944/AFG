package Health;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class FooterHealth {

    private WebDriver driver;

    public FooterHealth(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * FAST footer validation.
     * Each footer URL is validated ONLY ONCE per execution.
     */
    public void validateFooterLinksFast(Set<String> checkedUrls) {

        List<WebElement> footerLinks =
                driver.findElements(By.xpath("//footer//a[@href]"));

        if (footerLinks.isEmpty()) {
            HealthReportCollector.fail("Footer not found");
            return;
        }

        // Deduplicate footer URLs from DOM
        Set<String> uniqueUrls = new LinkedHashSet<>();

        for (WebElement link : footerLinks) {
            try {
                String href = link.getAttribute("href");
                if (href != null && !href.isEmpty()) {
                    uniqueUrls.add(href);
                }
            } catch (Exception ignored) {}
        }

        int validated = 0;

        for (String url : uniqueUrls) {

            // 🔒 GLOBAL DUPLICATE CHECK
            if (checkedUrls.contains(url)) {
                continue;
            }

            checkedUrls.add(url);

            if (validated >= 30) break; // safety cap

            int status = LinkHealth.getHttpStatus(url);

            if (status == 200 || status == 301 || status == 302) {
                HealthReportCollector.pass("Footer link OK : " + url);
            } else {
                HealthReportCollector.fail(
                        "Footer link FAILED\n" +
                        "  URL    : " + url + "\n" +
                        "  Status : " + status
                );
            }
            validated++;
        }
    }
}
