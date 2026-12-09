package no.vigo.azure.ad;

import com.microsoft.graph.requests.extensions.GraphServiceClient;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraphClientTransportTest {

    @Test
    void readsAUserThroughTheGraphSdkHttpTransport() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/users/test-user", exchange -> {
            try (exchange) {
                byte[] body = "{\"id\":\"test-user\"}".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
        });
        server.start();
        try {
            var client = GraphServiceClient.builder()
                    .authenticationProvider(request -> { })
                    .buildClient();
            client.setServiceRoot("http://127.0.0.1:" + server.getAddress().getPort());

            assertEquals("test-user", client.users("test-user").buildRequest().get().id);
        } finally {
            server.stop(0);
        }
    }
}
