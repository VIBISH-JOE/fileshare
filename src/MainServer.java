import com.sun.net.httpserver.*;
import java.io.*;
import java.net.*;
import java.nio.file.Files;

public class MainServer {

    public static void main(String[] args) throws Exception {

        new Thread(() -> {
            try {
                TransferEngine.receive();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", ex -> {
            File f = new File("web/index.html");
            byte[] data = Files.readAllBytes(f.toPath());
            ex.sendResponseHeaders(200, data.length);
            ex.getResponseBody().write(data);
            ex.close();
        });

        server.createContext("/app.js", ex -> {
            File f = new File("web/app.js");
            byte[] data = Files.readAllBytes(f.toPath());
            ex.sendResponseHeaders(200, data.length);
            ex.getResponseBody().write(data);
            ex.close();
        });

        server.createContext("/send", ex -> {
            BufferedReader br =
                    new BufferedReader(new InputStreamReader(ex.getRequestBody()));
            String[] parts = br.readLine().split("\\|");

            String path = parts[0];
            String ip = parts[1];

            new Thread(() -> {
                try {
                    TransferEngine.send(new File(path), ip);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

            ex.sendResponseHeaders(200, 0);
            ex.close();
        });

        server.createContext("/status", ex -> {
            byte[] data = TransferEngine.statusJson().getBytes();
            ex.getResponseHeaders().add("Content-Type", "application/json");
            ex.sendResponseHeaders(200, data.length);
            ex.getResponseBody().write(data);
            ex.close();
        });

        server.start();
        System.out.println("Open http://localhost:8080");
    }
}
