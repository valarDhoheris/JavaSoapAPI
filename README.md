SOAP Request Sender Utility

What this does
- Reads a SOAP request XML template from disk.
- Reads tag/value pairs from a CSV file or an Excel workbook (.xls/.xlsx).
- Replaces matching XML element text content by tag name with values from the CSV/Excel.
- Sends the resulting XML as a POST to a SOAP endpoint.
- Saves the response XML to a local file.

Files added
- `src/SOAPClient.java` - core utility with CSV and Excel readers, XML replacement, and HTTP POST.
- `src/Runner.java` - example main to call the utility.
- `pom.xml` - Maven project file (contains Apache POI for Excel support).
- `request_template_example.xml` - a small SOAP envelope example you can adapt.
- `values_example.csv` - example CSV with tag,value pairs.

Quick start (IDE)
1. Import the folder as a Maven project in your IDE (or plain Java project if you don't use Maven).
2. Place your XML template file (e.g. `request_template.xml`) into the project root or provide an absolute path.
3. Provide your tag/value data as either:
   - a CSV file (two columns: tag,value), or
   - an Excel workbook (.xls or .xlsx) where the first sheet's first two columns are tag and value.
4. Edit `src/Runner.java` and set `templateXml`, `excel`/`csv` path, `endpoint`, `soapAction`, `outputResponse` to your real paths and endpoint.
5. Run `Runner` from your IDE.

Quick start (command line, with Maven)
1. Open a terminal in the project root.
2. mvn -DskipTests package
3. java -cp target/soap-request-sender-1.0-SNAPSHOT.jar Runner

Format notes
- CSV: Simple two-column CSV: tag,value. Example: `UserId,12345`.
  - Current CSV parser is simplistic and does not support quoted commas. If your values contain commas, prefer `.xlsx` or ask me to add a robust CSV parser.
- Excel (.xls/.xlsx): The first sheet is read; first column is tag, second column is value. Empty rows or rows missing the second column are ignored.

Example
- `request_template_example.xml` and `values_example.csv` are included; run `Runner` after editing the endpoint to test.

Notes on behavior and next steps
- Namespace matching: element matching is done both by qualified name and by local name (so CSV tag `UserId` will match `ns:UserId`).
- Authentication: currently plain POST. If the SOAP endpoint requires auth (Basic, Bearer, or client cert), I can add support.
- If you'd like more robust CSV parsing, or additional validation or unit tests, I can add those next.
