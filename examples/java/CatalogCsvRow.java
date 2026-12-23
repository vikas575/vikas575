import java.util.List;
import java.util.StringJoiner;

/**
 * Encode one catalog export row as comma-separated values.
 * Run with: java CatalogCsvRow.java
 */
public class CatalogCsvRow {
    public static String encodeRow(List<String> fields) {
        if (fields.isEmpty()) {
            throw new IllegalArgumentException("A CSV row needs at least one field");
        }

        StringJoiner row = new StringJoiner(",", "", "\r\n");
        for (String field : fields) {
            // Quote every field so commas and line breaks stay inside the value.
            // Inside a quoted field, a literal double quote is written twice.
            row.add("\"" + field.replace("\"", "\"\"") + "\"");
        }
        return row.toString();
    }

    public static void main(String[] args) {
        System.out.print(encodeRow(List.of("sku", "name", "description")));
        // A CSV reader sees one product even though its description spans two lines.
        System.out.print(encodeRow(List.of("SKU-42", "Notebook, ruled", "5\" cover\nBlue")));
    }
}
