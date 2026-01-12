package Health;

import org.openqa.selenium.WebDriver;

public class DownloadHealth {

    private WebDriver driver;

    public DownloadHealth(WebDriver driver) {
        this.driver = driver;
    }

    public void validateDownload(String url) {
        try {
            driver.get(url);
            HealthReportCollector.pass("Download link accessible : " + url);
        } catch (Exception e) {
            HealthReportCollector.fail("Download failed : " + url);
        }
    }
}
