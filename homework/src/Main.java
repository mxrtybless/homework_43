import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class Main {

    public static void main(String[] args) {
        try {
            HttpServer server = makeServer();
            initRoutes(server);
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void initRoutes(HttpServer server) {
        server.createContext("/", Main::handleRoot);
        server.createContext("/apps/", Main::handleApps);
        server.createContext("/apps/profile", Main::handleProfile);
    }

    private static void handleRoot(HttpExchange exchange) {
        handleStaticFile(exchange);
    }


    private static void handleApps(HttpExchange exchange) {
        sendTextResponse(exchange, "Apps page");
    }

    private static void handleProfile(HttpExchange exchange) {
        sendTextResponse(exchange, "Profile page");
    }

    private static void handleStaticFile(HttpExchange exchange) {

        try {

            String requestPath = exchange.getRequestURI().getPath();

            if (requestPath.equals("/")) {
                requestPath = "/index.html";
            }

            Path file = Path.of("homework/static" + requestPath);

            if (!Files.exists(file)) {

                byte[] data =
                        "404 Not Found".getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(404, data.length);

                OutputStream out = exchange.getResponseBody();
                out.write(data);
                out.close();

                return;
            }

            byte[] data = Files.readAllBytes(file);

            exchange.getResponseHeaders().add(
                    "Content-Type",
                    getContentType(requestPath)
            );

            exchange.sendResponseHeaders(200, data.length);

            OutputStream out = exchange.getResponseBody();
            out.write(data);
            out.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Определение типа файла по расширению
    private static String getContentType(String path) {

        if (path.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }

        if (path.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }

        if (path.endsWith(".jpg")) {
            return "image/jpeg";
        }

        if (path.endsWith(".jpeg")) {
            return "image/jpeg";
        }

        if (path.endsWith(".png")) {
            return "image/png";
        }

        return "application/octet-stream";
    }

    private static void sendTextResponse(HttpExchange exchange, String text) {

        try {

            exchange.getResponseHeaders().add(
                    "Content-Type",
                    "text/plain; charset=utf-8"
            );

            byte[] data = text.getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(200, data.length);

            OutputStream out = exchange.getResponseBody();
            out.write(data);
            out.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static HttpServer makeServer() throws IOException {

        InetSocketAddress address =
                new InetSocketAddress("localhost", 8990);

        System.out.printf(
                "Запускаем сервер http://%s:%s%n",
                address.getHostName(),
                address.getPort()
        );

        return HttpServer.create(address, 50);
    }
}