import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Inspect a CSV export with HEAD before downloading it with GET.
 * Run: java HeadCsvExport.java
 * Inspect: curl -I http://127.0.0.1:8080/exports/prices.csv
 * Download: curl -i http://127.0.0.1:8080/exports/prices.csv
 */
public class HeadCsvExport {
    private static final String PATH = "/exports/prices.csv";
    private static final byte[] CSV =
            "item,price\r\nNotebook,₹120\r\n".getBytes(StandardCharsets.UTF_8);

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext(PATH, HeadCsvExport::serve);
        server.start();
        System.out.println("Listening on http://127.0.0.1:" + server.getAddress().getPort() + PATH);
    }

    private static void serve(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!PATH.equals(exchange.getRequestURI().getRawPath())) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            String method = exchange.getRequestMethod();
            if (!method.equals("GET") && !method.equals("HEAD")) {
                exchange.getResponseHeaders().set("Allow", "GET, HEAD");
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            exchange.getResponseHeaders().set("Content-Type", "text/csv; charset=utf-8");
            if (method.equals("HEAD")) {
                // Advertise the GET payload's byte length, even though HEAD sends no body.
                exchange.getResponseHeaders().set("Content-Length", Integer.toString(CSV.length));
                exchange.sendResponseHeaders(200, -1);
                return;
            }
            exchange.sendResponseHeaders(200, CSV.length);
            exchange.getResponseBody().write(CSV);
        }
    }
}
