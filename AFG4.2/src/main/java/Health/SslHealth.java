package Health;

import java.net.URL;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Date;

import javax.net.ssl.HttpsURLConnection;

public class SslHealth {

    public void validateSsl(String httpsUrl) {

    	if (httpsUrl == null || !httpsUrl.startsWith("https")) {
    	    HealthReportCollector.pass(
    	        "SSL not applicable : Website is using HTTP"
    	    );
    	    return;
    	}

        try {
            URL url = new URL(httpsUrl);
            HttpsURLConnection connection =
                    (HttpsURLConnection) url.openConnection();

            connection.connect();

            Certificate[] certificates =
                    connection.getServerCertificates();

            if (certificates == null || certificates.length == 0) {
                HealthReportCollector.fail("SSL certificate not found");
                return;
            }

            X509Certificate cert =
                    (X509Certificate) certificates[0];

            Date expiryDate = cert.getNotAfter();

            HealthReportCollector.pass(
                    "SSL certificate expiry date : " + expiryDate
            );

        } catch (Exception e) {
            HealthReportCollector.fail(
                    "SSL validation failed : " + e.getMessage()
            );
        }
    }
}
