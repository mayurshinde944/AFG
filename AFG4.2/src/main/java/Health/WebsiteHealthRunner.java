package Health;

import java.net.URI;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

import org.openqa.selenium.WebDriver;

import Utilities.AppProperties;
import Utilities.DriverFactory;

public class WebsiteHealthRunner {

    private static final int MAX_DEPTH =
            Integer.parseInt(AppProperties.getProperty("maxDepth"));

    private final boolean deepCrawlEnabled =
            Boolean.parseBoolean(AppProperties.getProperty("enableDeepCrawl"));

    private final int maxFastLinks =
            Integer.parseInt(AppProperties.getProperty("maxFastLinks"));

    private final boolean imageHealthEnabled =
            Boolean.parseBoolean(AppProperties.getProperty("enableImageHealth"));

    private final WebDriver driver;
    private final String allowedHost;

    private final PageHealth pageHealth;
    private final LinkHealth linkHealth;
    private final NavigationHealth navigationHealth;
    private final FooterHealth footerHealth;
    private final SslHealth sslHealth;
    private final ImageHealthPage imageHealth;

    // 🔒 GLOBAL UNIQUE URL TRACKER
    private final Set<String> checkedUrls = new LinkedHashSet<>();
    private final Queue<UrlNode> pendingUrls = new LinkedList<>();

    public WebsiteHealthRunner() {

        this.driver = DriverFactory.getInstance().getDriver();

        String baseUrl = AppProperties.getProperty("siteUrl");
        this.allowedHost = extractHost(baseUrl);

        this.pageHealth = new PageHealth(driver);
        this.linkHealth = new LinkHealth(driver, allowedHost);
        this.navigationHealth = new NavigationHealth(driver);
        this.footerHealth = new FooterHealth(driver);
        this.sslHealth = new SslHealth();
        this.imageHealth = new ImageHealthPage(driver);
    }

    public void startHealthCheck() {

        String baseUrl = normalize(AppProperties.getProperty("siteUrl"));

        // ✅ SSL only once
        sslHealth.validateSsl(baseUrl);

        checkedUrls.add(baseUrl);
        pendingUrls.add(new UrlNode(baseUrl, 0));

        while (!pendingUrls.isEmpty()) {

            UrlNode node = pendingUrls.poll();
            String currentUrl = node.url;
            int depth = node.depth;

            if (!pageHealth.openAndValidate(currentUrl)) {
                continue;
            }

            // 🔍 NEW: inspect page links (NO navigation)
            pageHealth.logPageLinkScope(allowedHost, checkedUrls);

            if (imageHealthEnabled) {
                imageHealth.validateImages(currentUrl);
            }

            // 🏠 HOME PAGE ONLY
            if (depth == 0) {

                navigationHealth.validateDropdownHealth();
                enqueue(
                        navigationHealth.validateNavigationAndCollectUrls(),
                        depth + 1
                );

                // Footer validated ONCE & deduplicated
                footerHealth.validateFooterLinksFast(checkedUrls);
            }

            // 🔁 Internal link validation
            if (depth < MAX_DEPTH) {

                if (deepCrawlEnabled && depth == 0) {
                    enqueue(
                            linkHealth.clickLinksAndCollectUrls(checkedUrls),
                            depth + 1
                    );
                } else {
                    linkHealth.validateInternalLinksFast(maxFastLinks);
                }
            }
        }

        HealthReportCollector.printSummary();
    }

    /* ================= Helpers ================= */

    private void enqueue(Iterable<String> urls, int depth) {

        if (urls == null || depth > MAX_DEPTH) return;

        for (String url : urls) {

            String normalized = normalize(url);
            if (normalized == null) continue;

            String host = extractHost(normalized);
            if (host != null && !host.equalsIgnoreCase(allowedHost)) continue;

            if (checkedUrls.add(normalized)) {
                pendingUrls.add(new UrlNode(normalized, depth));
            }
        }
    }

    private String extractHost(String url) {
        try {
            return new URI(url).getHost();
        } catch (Exception e) {
            return null;
        }
    }

    private String normalize(String url) {
        try {
            URI uri = new URI(url);
            String path = uri.getPath();
            if (path == null || path.isEmpty()) path = "/";
            if (path.endsWith("/") && path.length() > 1) {
                path = path.substring(0, path.length() - 1);
            }
            return uri.getScheme() + "://" + uri.getHost() + path;
        } catch (Exception e) {
            return null;
        }
    }

    private static class UrlNode {
        String url;
        int depth;
        UrlNode(String url, int depth) {
            this.url = url;
            this.depth = depth;
        }
    }
}
