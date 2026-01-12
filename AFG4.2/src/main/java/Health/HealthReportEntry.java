package Health;

public class HealthReportEntry {

    public String status;        // PASS / FAIL
    public String category;      // Page / Link / SSL / Scope / IMAGE
    public String url;
    public String sourcePage;
    public long loadTime;
    public long latency;
    public String message;

    public HealthReportEntry(
            String status,
            String category,
            String url,
            String sourcePage,
            long loadTime,
            long latency,
            String message
    ) {
        this.status = status;
        this.category = category;
        this.url = url;
        this.sourcePage = sourcePage;
        this.loadTime = loadTime;
        this.latency = latency;
        this.message = message;
    }
}
