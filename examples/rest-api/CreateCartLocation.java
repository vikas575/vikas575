import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Run with Java 21+: java CreateCartLocation.java
 * Create an empty cart: curl -i -X POST http://127.0.0.1:8080/carts
 * GET the path returned in Location on the same host to retrieve that cart.
 * The demo keeps carts in memory for the lifetime of the server.
 */
public class CreateCartLocation {
    private static final String COLLECTION = "/carts";
    private static final Set<String> cartIds = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) throws IOException {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext(COLLECTION, CreateCartLocation::handle);
        server.start();
        System.out.println("Listening on http://127.0.0.1:" + server.getAddress().getPort());
    }

    private static void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getRawPath();
            if (path.equals(COLLECTION)) {
                if (!exchange.getRequestMethod().equals("POST")) {
                    methodNotAllowed(exchange, "POST");
                    return;
                }
                String id = UUID.randomUUID().toString();
                cartIds.add(id);
                exchange.getResponseHeaders().set("Location", COLLECTION + "/" + id);
                sendCart(exchange, 201, id);
                return;
            }

            String prefix = COLLECTION + "/";
            if (!path.startsWith(prefix) || !cartIds.contains(path.substring(prefix.length()))) {
                exchange.sendResponseHeaders(404, -1);
                return;
            }
            if (!exchange.getRequestMethod().equals("GET")) {
                methodNotAllowed(exchange, "GET");
                return;
            }
            sendCart(exchange, 200, path.substring(prefix.length()));
        }
    }

    private static void sendCart(HttpExchange exchange, int status, String id) throws IOException {
        String json = "{\"id\":\"" + id + "\",\"items\":[]}";
        byte[] body = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, body.length);
        exchange.getResponseBody().write(body);
    }

    private static void methodNotAllowed(HttpExchange exchange, String allowed) throws IOException {
        exchange.getResponseHeaders().set("Allow", allowed);
        exchange.sendResponseHeaders(405, -1);
    }
}
