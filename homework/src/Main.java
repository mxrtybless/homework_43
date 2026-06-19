import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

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
        sendTextResponse(exchange, "Root page");
    }

    private static void handleApps(HttpExchange exchange) {
        sendTextResponse(exchange, "Apps page");
    }

    private static void handleProfile(HttpExchange exchange) {
        sendTextResponse(exchange, "Profile page");
    }

    private static void sendTextResponse(HttpExchange exchange, String text) {
        try {
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");

            byte[] data = text.getBytes(StandardCharsets.UTF_8);

            exchange.sendResponseHeaders(200, data.length);

            OutputStream out = exchange.getResponseBody();
            out.write(data);
            out.flush();
            out.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void writeHeaders(PrintWriter writer, String type, Headers headers) {
        headers.forEach((k, v) -> writer.println(k + ":" + v));
    }

    private static PrintWriter getWriterFrom(HttpExchange exchange) {
        OutputStream out = exchange.getResponseBody();
        Charset charset = StandardCharsets.UTF_8;
        return new PrintWriter(out, false, charset);
    }

    private static HttpServer makeServer() throws IOException {
        String host = "localhost";
        InetSocketAddress address = new InetSocketAddress(host, 8990);

        System.out.printf(
                "Запускаем сервер http://%s:%s%n",
                address.getHostName(),
                address.getPort()
        );

        HttpServer server = HttpServer.create(address, 50);

        return server;
    }
}