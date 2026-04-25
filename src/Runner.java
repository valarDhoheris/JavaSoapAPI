import java.util.logging.Level;
import java.util.logging.Logger;

public class Runner {
    private static final Logger LOGGER = Logger.getLogger(Runner.class.getName());

    public static void main(String[] args) {
        // Example usage. Adjust paths and URL before running.
        String templateXml = "request_template.xml"; // relative to project root or absolute
        String excel = "values_example.csv"; // sample CSV included
        String endpoint = "https://example.com/soap-endpoint";
        String soapAction = ""; // optional
        String outputResponse = "response_output.xml";
        try {
            SOAPClient.run(templateXml, excel, endpoint, soapAction, outputResponse);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error running SOAPClient", e);
            System.exit(1);
        }
    }
}
