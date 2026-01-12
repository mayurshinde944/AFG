package Health;

import java.net.URI;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import Utilities.AppProperties;

public class PageHealth {

    private final WebDriver driver;

    private final long slowPageThreshold =
            Long.parseLong(AppProperties.getProperty("slowPageThreshold"));

    // 🔑 Error keywords loaded from properties (comma-separated)
    private final String[] errorKeywords =
            AppProperties.getProperty("pageErrorKeywords")
                         .toLowerCase()
                         .split(",");

    public PageHealth(WebDriver driver) {
        this.driver = driver;
    }

    /**
     * Opens a page and validates page health
     */
    public boolean openAndValidate(String url) {

        try {
            long startTime = System.currentTimeMillis();
            driver.get(url);
            long loadTime = System.currentTimeMillis() - startTime;
            long latency = getLatency();

            String title = driver.getTitle();
            String currentUrl = driver.getCurrentUrl();

            // ❌ Title missing → invalid page
            if (title == null || title.trim().isEmpty()) {
                HealthReportCollector.fail(
                        "Page loaded but title missing\n" +
                        "  URL : " + currentUrl
                );
                return false;
            }

            // ❌ Broken page text detection (NEW)
            if (containsErrorText()) {
                HealthReportCollector.fail(
                        "Page loaded but content indicates ERROR\n" +
                        "  URL   : " + currentUrl + "\n" +
                        "  Title : " + title
                );
                return false;
            }

            String status =
                    loadTime > slowPageThreshold ? "Page loaded (SLOW)" : "Page loaded";

            HealthReportCollector.pass(
                    status + "\n" +
                    "  URL       : " + currentUrl + "\n" +
                    "  Load time : " + loadTime + " ms\n" +
                    "  Latency   : " + latency + " ms"
            );

            return true;

        } catch (Exception e) {
            HealthReportCollector.fail(
                    "Page load failed\n" +
                    "  URL : " + url
            );
            return false;
        }
    }

    /**
     * 🔍 INSPECTION ONLY
     * Logs internal vs external links on the page
     */
    public void logPageLinkScope(String allowedHost, Set<String> checkedUrls) {

        List<WebElement> links = driver.findElements(By.tagName("a"));

        Set<String> internalLinks = new HashSet<>();
        Set<String> externalLinks = new LinkedHashSet<>();

        for (WebElement link : links) {
            try {
                String href = link.getAttribute("href");
                if (href == null || href.isEmpty()) continue;

                URI uri = new URI(href);
                String host = uri.getHost();
                if (host == null) continue;

                if (checkedUrls.contains(href)) continue;

                if (host.equalsIgnoreCase(allowedHost)) {
                    internalLinks.add(href);
                } else {
                    externalLinks.add(href);
                }

            } catch (Exception ignored) {}
        }

        StringBuilder report = new StringBuilder();
        report.append("Page link scope\n")
              .append("  Internal links found : ").append(internalLinks.size()).append("\n")
              .append("  External links found : ").append(externalLinks.size());

        if (!externalLinks.isEmpty()) {
            report.append("\n  External links:");
            int count = 0;
            for (String ext : externalLinks) {
                if (count >= 5) {
                    report.append("\n    ...more external links omitted");
                    break;
                }
                report.append("\n    - ").append(ext);
                count++;
            }
        }

        HealthReportCollector.pass(report.toString());
    }

    /**
     * 🔴 Detects soft error pages by checking body text
     */
    private boolean containsErrorText() {
        try {
            String bodyText = driver.findElement(By.tagName("body"))
                                    .getText()
                                    .toLowerCase();

            for (String keyword : errorKeywords) {
                if (bodyText.contains(keyword.trim())) {
                    return true;
                }
            }
            return false;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 📡 Latency (TTFB)
     */
    private long getLatency() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            return (Long) js.executeScript(
                    "var t = window.performance.timing;" +
                    "return t.responseStart - t.requestStart;"
            );
        } catch (Exception e) {
            return -1;
        }
    }
}
