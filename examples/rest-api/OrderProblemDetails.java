import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Serve an order as JSON and a missing order as an RFC 9457 problem document.
 * Run with Java 21+: java OrderProblemDetails.java
 * Try: curl -i http://127.0.0.1:8080/orders/42
 * Then: curl -i http://127.0.0.1:8080/orders/99
 */
public class OrderProblemDetails {
    private static final Map<String, String> ORDERS = Map.of(
            "/orders/42", "{\"id\":42,\"status\":\"packed\"}");

    // about:blank uses the HTTP status code as the problem type.
    private static final String MISSING_ORDER = """
            {
              "type": "about:blank",
              "title": "Not Found",
              "status": 404,
              "detail": "No order exists at the requested URI."
            }
            """;

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/orders/", OrderProblemDetails::getOrder);
        server.start();
        System.out.println("Listening on http://127.0.0.1:" + server.getAddress().getPort());
    }

    private static void getOrder(HttpExchange exchange) throws IOException {
        try (exchange) {
            if (!exchange.getRequestMethod().equals("GET")) {
                exchange.getResponseHeaders().set("Allow", "GET");
                exchange.sendResponseHeaders(405, -1);
                return;
            }
            String order = ORDERS.get(exchange.getRequestURI().getRawPath());
            if (order == null) {
                sendJson(exchange, 404, "application/problem+json", MISSING_ORDER);
            } else {
                sendJson(exchange, 200, "application/json", order);
            }
        }
    }

    private static void sendJson(HttpExchange exchange, int status, String mediaType, String json)
            throws IOException {
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", mediaType);
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }
}
