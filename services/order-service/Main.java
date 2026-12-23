import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

public class Main {
    private static final String NAME = "order-service";
    private static final int PORT = 8202;
    private static final String[] DEPENDENCIES = {"http://127.0.0.1:8203", "http://127.0.0.1:8204", "http://127.0.0.1:8205", "http://127.0.0.1:8206", "http://127.0.0.1:8207"};
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", PORT), 0);
        server.createContext("/health", exchange -> {
            byte[] body = ("{\"service\":\"" + NAME + "\",\"status\":\"ok\"}").getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) { out.write(body); }
        });
        server.createContext("/", exchange -> {
            StringBuilder response = new StringBuilder("service=").append(NAME).append("\n");
            boolean ok = true;
            for (String dependency : DEPENDENCIES) {
                try {
                    var request = HttpRequest.newBuilder(URI.create(dependency + "/health")).timeout(Duration.ofSeconds(3)).GET().build();
                    var result = CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                    response.append(dependency).append(" ").append(result.statusCode()).append(" ").append(result.body()).append("\n");
                    if (result.statusCode() != 200) ok = false;
                } catch (Exception e) { response.append(dependency).append(" unavailable\n"); ok = false; }
            }
            byte[] body = response.toString().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
            exchange.sendResponseHeaders(ok ? 200 : 502, body.length);
            try (var out = exchange.getResponseBody()) { out.write(body); }
        });
        server.start();
        System.out.println(NAME + " listening on http://127.0.0.1:" + PORT);
    }
}
