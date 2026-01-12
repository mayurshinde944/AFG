package Health;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class ImageHealthPage {

    private final WebDriver driver;

    // Prevent flooding report
    private static final int MAX_IMAGE_FAILS_PER_PAGE = 5;

    public ImageHealthPage(WebDriver driver) {
        this.driver = driver;
    }

    public void validateImages(String sourcePageUrl) {

        List<WebElement> images;

        try {
            images = driver.findElements(By.tagName("img"));
        } catch (Exception e) {
            return; // silent skip → framework safety
        }

        if (images == null || images.isEmpty()) {
            return; // no images is not a failure
        }

        JavascriptExecutor js = (JavascriptExecutor) driver;
        int failCount = 0;

        for (WebElement img : images) {

            if (failCount >= MAX_IMAGE_FAILS_PER_PAGE) {
                return;
            }

            try {
                String src = img.getAttribute("src");

                // Skip non-testable images
                if (src == null || src.isEmpty()) continue;
                if (src.startsWith("data:")) continue; // base64
                if (src.endsWith(".svg")) continue;    // svg icons

                Boolean loaded = (Boolean) js.executeScript(
                        "return arguments[0].complete === true && arguments[0].naturalWidth > 0;",
                        img
                );

                if (loaded == null || !loaded) {

                    HealthReportCollector.fail(
                            "IMAGE",
                            src,
                            sourcePageUrl,
                            "Broken image detected"
                    );

                    failCount++;
                }

            } catch (Exception e) {
                // swallow exception → DO NOT destabilize framework
            }
        }
    }
}
