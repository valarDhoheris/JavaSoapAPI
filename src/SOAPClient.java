import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;

public class SOAPClient {

    // Reads a CSV file (tag,value) and returns a map of tagName -> value.
    // NOTE: For simplicity we ask the user to save the Excel sheet as CSV and provide that path.
    public static Map<String, String> readValuesFromCsv(String csvPath) throws Exception {
        Map<String, String> map = new HashMap<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(csvPath), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                // simple CSV split on comma; doesn't support quoted commas
                String[] parts = line.split(",", 2);
                if (parts.length < 2) continue;
                String tag = parts[0].trim();
                String val = parts[1].trim();
                if (!tag.isEmpty()) map.put(tag, val);
            }
        }
        return map;
    }

    // Reads an Excel (.xls/.xlsx) file and returns a map of tagName -> value from the first two columns
    public static Map<String, String> readValuesFromExcel(String excelPath) throws Exception {
        Map<String, String> map = new HashMap<>();
        try (InputStream in = new FileInputStream(excelPath);
             Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet == null) return map;
            for (Row row : sheet) {
                if (row == null) continue;
                Cell c0 = row.getCell(0);
                Cell c1 = row.getCell(1);
                if (c0 == null || c1 == null) continue;
                String tag = c0.toString().trim();
                String val = c1.toString().trim();
                if (!tag.isEmpty()) map.put(tag, val);
            }
        }
        return map;
    }

    // Reads XML file into Document
    public static Document readXml(String xmlPath) throws Exception {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        dbFactory.setNamespaceAware(true);
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        try (InputStream in = new FileInputStream(xmlPath)) {
            return dBuilder.parse(in);
        }
    }

    // Replace elements text content by tag name
    public static void replaceValues(Document doc, Map<String, String> replacements) {
        for (Map.Entry<String, String> e : replacements.entrySet()) {
            String tag = e.getKey();
            String value = e.getValue();
            // Try matching by qualified name
            NodeList nodes = doc.getElementsByTagName(tag);
            for (int i = 0; i < nodes.getLength(); i++) {
                nodes.item(i).setTextContent(value);
            }
            // Also try matching by local name in any namespace (handles prefixes like ns:UserId)
            NodeList nsNodes = doc.getElementsByTagNameNS("*", tag);
            for (int i = 0; i < nsNodes.getLength(); i++) {
                nsNodes.item(i).setTextContent(value);
            }
        }
    }

    // Write Document to file
    public static void writeXml(Document doc, String outputPath) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
        try (FileOutputStream out = new FileOutputStream(outputPath)) {
            t.transform(new DOMSource(doc), new StreamResult(out));
        }
    }

    public static String documentToString(Document doc) throws Exception {
        TransformerFactory tf = TransformerFactory.newInstance();
        Transformer t = tf.newTransformer();
        t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "no");
        t.setOutputProperty(OutputKeys.INDENT, "yes");
        StringWriter sw = new StringWriter();
        t.transform(new DOMSource(doc), new StreamResult(sw));
        return sw.toString();
    }

    // POST SOAP XML and return response body
    public static String postSoap(String endpointUrl, String xmlPayload, String soapAction) throws Exception {
        URL url = new URL(endpointUrl);
        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("POST");
        con.setDoOutput(true);
        con.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
        if (soapAction != null && !soapAction.isEmpty()) {
            con.setRequestProperty("SOAPAction", soapAction);
        }
        try (OutputStream os = con.getOutputStream()) {
            os.write(xmlPayload.getBytes(StandardCharsets.UTF_8));
        }
        int code = con.getResponseCode();
        InputStream is = (code >= 200 && code < 400) ? con.getInputStream() : con.getErrorStream();
        String res = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        return res;
    }

    // Small runner method. The 'excelCsvPath' should be a CSV with two columns: tag,value
    public static void run(String templateXmlPath, String dataPath, String endpointUrl, String soapAction, String outputResponsePath) throws Exception {
        Document doc = readXml(templateXmlPath);
        Map<String, String> replacements;
        String lower = dataPath.toLowerCase();
        if (lower.endsWith(".xlsx") || lower.endsWith(".xls")) {
            replacements = readValuesFromExcel(dataPath);
        } else {
            replacements = readValuesFromCsv(dataPath);
        }
        replaceValues(doc, replacements);
        String finalRequest = documentToString(doc);
        // write final request for debugging
        Files.write(Paths.get("final_request.xml"), finalRequest.getBytes(StandardCharsets.UTF_8));
        String response = postSoap(endpointUrl, finalRequest, soapAction);
        Files.write(Paths.get(outputResponsePath), response.getBytes(StandardCharsets.UTF_8));
        System.out.println("Response saved to: " + outputResponsePath);
    }
}
