import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Run with Java 21+: java DeleteSavedSearch.java
 * Try twice: curl -i -X DELETE http://127.0.0.1:8080/saved-searches/open
 * The first DELETE returns 204, the retry returns 404. Both leave the search absent.
 * Restart the demo to restore the two sample searches.
 */
public class DeleteSavedSearch {
    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        var searches = new ConcurrentHashMap<>(Map.of(
                "/saved-searches/open", "{\"query\":\"status:open\"}",
                "/saved-searches/closed", "{\"query\":\"status:closed\"}"));
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/saved-searches/", exchange -> handle(exchange, searches));
        server.start();
        System.out.println("Listening on http://127.0.0.1:" + server.getAddress().getPort());
    }

    private static void handle(HttpExchange exchange, Map<String, String> searches) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getRawPath();
            switch (exchange.getRequestMethod()) {
                case "DELETE" -> {
                    String removed = searches.remove(path);
                    exchange.sendResponseHeaders(removed == null ? 404 : 204, -1);
                }
                case "GET" -> {
                    String search = searches.get(path);
                    if (search == null) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }
                    byte[] body = search.getBytes(StandardCharsets.UTF_8);
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, body.length);
                    exchange.getResponseBody().write(body);
                }
                default -> {
                    exchange.getResponseHeaders().set("Allow", "GET, DELETE");
                    exchange.sendResponseHeaders(405, -1);
                }
            }
        }
    }
}
