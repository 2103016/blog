import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;

public class BlogServer {
    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", new StaticFileHandler("index.html"));
        server.createContext("/index.html", new StaticFileHandler("index.html"));
        server.createContext("/post.html", new StaticFileHandler("post.html"));
        server.createContext("/style.css", new StaticFileHandler("style.css"));
        System.out.println("Server started at http://localhost:8080");
        server.setExecutor(null);
        server.start();
    }

    static class StaticFileHandler implements HttpHandler {
        private final String fileName;
        StaticFileHandler(String fileName) {
            this.fileName = fileName;
        }
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            byte[] response = Files.readAllBytes(Paths.get("blogapp", fileName));
            String contentType = "text/html";
            if (fileName.endsWith(".css")) contentType = "text/css";
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
    }
}
