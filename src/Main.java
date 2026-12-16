
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Main {

    public static void main(String[] args) throws Exception {

        Properties config = new Properties();

        String configPath = System.getProperty(
            "config.file",
            "config/application.properties"
        );

        try (var input = Files.newInputStream(Path.of(configPath))) {
            config.load(input);
        }

        int port = Integer.parseInt(
            config.getProperty("server.port", "8080")
        );

        String message = config.getProperty(
            "app.message",
            "Legacy Java Application Running!"
        );

        HttpServer server = HttpServer.create(
            new InetSocketAddress(port), 0
        );

        server.createContext("/", exchange -> {

            String response =
                "<h1>Legacy Java Application</h1>" +
                "<p>" + message + "</p>" +
                "<p>Successfully running!</p>";

            byte[] data = response.getBytes(StandardCharsets.UTF_8);

            exchange.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, data.length);

            try (var output = exchange.getResponseBody()) {
                output.write(data);
            }
        });

        server.start();

        System.out.println("Application running on port " + port);
        System.out.println("Configuration: " + configPath);
    }
}
