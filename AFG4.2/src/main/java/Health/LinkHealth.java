package Health;

import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class LinkHealth {

    private final WebDriver driver;
    private final String allowedHost;

    public LinkHealth(WebDriver driver, String allowedHost) {
        this.driver = driver;
        this.allowedHost = allowedHost;
    }

    // 🔴 DEEP crawl (existing – unchanged)
    public List<String> clickLinksAndCollectUrls(Set<String> checkedUrls) {

        List<String> discoveredUrls = new ArrayList<>();
        Set<String> uniqueLinks = new LinkedHashSet<>();

        String sourcePage = driver.getCurrentUrl();
        List<WebElement> links = driver.findElements(By.tagName("a"));

        for (WebElement link : links) {
            try {
                String href = link.getAttribute("href");
                if (isValidLink(href)) {
                    uniqueLinks.add(resolve(sourcePage, href));
                }
            } catch (Exception ignored) {}
        }

        for (String url : uniqueLinks) {

            String normalized = normalize(url);
            if (normalized == null) continue;

            String host = extractHost(normalized);
            if (host != null && !host.equalsIgnoreCase(allowedHost)) {
                HealthReportCollector.failOutOfScope(sourcePage, normalized);
                continue;
            }

            if (checkedUrls.contains(normalized)) continue;

            try {
                long start = System.currentTimeMillis();
                driver.get(normalized);
                long loadTime = System.currentTimeMillis() - start;
                long latency = getLatency();

                String title = driver.getTitle();
                String finalUrl = driver.getCurrentUrl();

                if (title != null && !title.isEmpty()) {
                    HealthReportCollector.pass(
                            "Link accessible : " + finalUrl +
                            "\n  Load time : " + loadTime + " ms" +
                            "\n  Latency   : " + latency + " ms"
                    );
                    discoveredUrls.add(normalize(finalUrl));
                    checkedUrls.add(normalize(finalUrl));
                } else {
                    HealthReportCollector.fail("Invalid page : " + normalized);
                }

            } catch (Exception e) {
                HealthReportCollector.fail("Link failed : " + normalized);
            }
        }
        return discoveredUrls;
    }

    // 🟢 FAST internal link validation (NEW)
    public void validateInternalLinksFast(int maxLinks) {

        List<WebElement> links = driver.findElements(By.tagName("a"));
        int checked = 0;
        String sourcePage = driver.getCurrentUrl();

        for (WebElement link : links) {

            if (checked >= maxLinks) break;

            String href = link.getAttribute("href");
            if (!isValidLink(href)) continue;

            String resolved = resolve(sourcePage, href);
            String normalized = normalize(resolved);
            if (normalized == null) continue;

            String host = extractHost(normalized);
            if (host != null && !host.equalsIgnoreCase(allowedHost)) continue;

            int status = getHttpStatus(normalized);

            if (status == 200 || status == 301 || status == 302) {
                HealthReportCollector.pass("Internal link OK (FAST) : " + normalized);
            } else {
                HealthReportCollector.fail(
                        "Internal link FAILED (FAST)\n" +
                        "  Source : " + sourcePage +
                        "\n  Target : " + normalized +
                        "\n  Status : " + status
                );
            }
            checked++;
        }
    }

    // 🧠 HTTP check helper
    public static int getHttpStatus(String url) {
        try {
            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("HEAD");
            conn.setConnectTimeout(4000);
            conn.connect();
            return conn.getResponseCode();
        } catch (Exception e) {
            return -1;
        }
    }

    /* ================= Helpers ================= */

    private boolean isValidLink(String href) {
        if (href == null || href.isEmpty()) return false;
        return !(href.startsWith("javascript")
              || href.startsWith("mailto")
              || href.startsWith("tel")
              || href.startsWith("#"));
    }

    private String resolve(String baseUrl, String link) {
        try { return new URI(baseUrl).resolve(link).toString(); }
        catch (Exception e) { return link; }
    }

    private String extractHost(String url) {
        try { return new URI(url).getHost(); }
        catch (Exception e) { return null; }
    }

    private String normalize(String url) {
        try {
            URI uri = new URI(url);
            String path = uri.getPath();
            if (path == null || path.isEmpty()) path = "/";
            if (path.endsWith("/") && path.length() > 1)
                path = path.substring(0, path.length() - 1);
            return uri.getScheme() + "://" + uri.getHost() + path;
        } catch (Exception e) {
            return null;
        }
    }

    private long getLatency() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            return (Long) js.executeScript(
                    "var t=performance.timing;return t.responseStart-t.requestStart;");
        } catch (Exception e) {
            return -1;
        }
    }
}
