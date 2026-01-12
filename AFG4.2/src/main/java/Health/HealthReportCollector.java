package Health;

import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HealthReportCollector {

    private static final List<HealthReportEntry> entries = new ArrayList<>();
    private static final Set<String> outOfScopeDedup = new HashSet<>();

    private HealthReportCollector() {}

    /* =========================================================
       PASS METHODS
       ========================================================= */

    // ✅ OLD STYLE PASS (backward compatible)
    public static void pass(String message) {
        entries.add(new HealthReportEntry(
                "PASS",
                "General",
                "-",
                "-",
                -1,
                -1,
                message
        ));
        System.out.println("[PASS] " + message);
    }

    // ✅ NEW STRUCTURED PASS
    public static void pass(
            String category,
            String url,
            long loadTime,
            long latency,
            String message
    ) {
        entries.add(new HealthReportEntry(
                "PASS",
                category,
                url,
                "-",
                loadTime,
                latency,
                message
        ));
        System.out.println("[PASS] " + message);
    }

    /* =========================================================
       FAIL METHODS
       ========================================================= */

    // ✅ OLD STYLE FAIL (backward compatible)
    public static void fail(String message) {
        entries.add(new HealthReportEntry(
                "FAIL",
                "General",
                "-",
                "-",
                -1,
                -1,
                message
        ));
        System.out.println("[FAIL] " + message);
    }

    // ✅ NEW STRUCTURED FAIL
    public static void fail(
            String category,
            String url,
            String sourcePage,
            String message
    ) {
        entries.add(new HealthReportEntry(
                "FAIL",
                category,
                url,
                sourcePage,
                -1,
                -1,
                message
        ));
        System.out.println("[FAIL] " + message);
    }

    /* =========================================================
       OUT-OF-SCOPE FAIL (DEDUPLICATED)
       ========================================================= */

    public static void failOutOfScope(String sourcePage, String targetLink) {

        if (outOfScopeDedup.contains(targetLink)) return;
        outOfScopeDedup.add(targetLink);

        String msg =
                "Out-of-scope host linked | Found on: " +
                sourcePage + " | Target: " + targetLink;

        entries.add(new HealthReportEntry(
                "FAIL",
                "Scope",
                targetLink,
                sourcePage,
                -1,
                -1,
                msg
        ));

        System.out.println("[FAIL] " + msg);
    }

    /* =========================================================
       SUMMARY + CSV EXPORT
       ========================================================= */

    public static void printSummary() {

        long passCount = entries.stream()
                .filter(e -> "PASS".equals(e.status))
                .count();

        long failCount = entries.stream()
                .filter(e -> "FAIL".equals(e.status))
                .count();

        System.out.println("\n========== WEBSITE HEALTH SUMMARY ==========");
        System.out.println("PASSED : " + passCount);
        System.out.println("FAILED : " + failCount);
        System.out.println("===========================================");

        exportCsv();
    }

    private static void exportCsv() {

        String filePath = "target/website-health-report.csv";

        try (FileWriter writer = new FileWriter(filePath)) {

            writer.write(
                "Status,Category,URL,Source Page,Load Time(ms),Latency(ms),Message\n"
            );

            for (HealthReportEntry e : entries) {
                writer.write(String.format(
                        "%s,%s,%s,%s,%s,%s,%s\n",
                        e.status,
                        e.category,
                        clean(e.url),
                        clean(e.sourcePage),
                        e.loadTime,
                        e.latency,
                        clean(e.message)
                ));
            }

            System.out.println("\n📄 CSV report generated at: " + filePath);

        } catch (Exception e) {
            System.out.println("[ERROR] Failed to generate CSV report");
        }
    }

    private static String clean(String value) {
        if (value == null) return "";
        return value.replace(",", " ");
    }
}
