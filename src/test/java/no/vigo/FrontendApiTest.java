package no.vigo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.graph.models.extensions.Invitation;
import no.vigo.azure.ad.UserService;
import no.vigo.provisioning.qlik.QlikUserService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "server.address=127.0.0.1",
        "fint.azure.client.id=00000000-0000-0000-0000-000000000001",
        "fint.azure.client.secret=test-secret",
        "fint.azure.tenant=00000000-0000-0000-0000-000000000002",
        "fint.azure.qlik.users.owner=owner@example.test",
        "fint.azure.qlik.synchronize-users=false",
        "management.health.db.enabled=false",
        "spring.datasource.url=jdbc:oracle:thin:@127.0.0.1:1/test"
})
class FrontendApiTest {

    @LocalServerPort
    int port;

    @MockitoBean
    UserService userService;

    @MockitoBean
    QlikUserService qlikUserService;

    @Test
    void servesGraphUsersAsJsonForTheFrontend() throws Exception {
        JsonObject user = new JsonObject();
        user.addProperty("mail", "user@example.test");
        user.addProperty("displayName", "Example User");
        when(userService.getUsersByManager("owner@example.test")).thenReturn(List.of(user));

        HttpRequest request = HttpRequest.newBuilder(endpoint("/api/user"))
                .header("x-upn", "caller@example.test")
                .GET()
                .build();
        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals(user, JsonParser.parseString(response.body()).getAsJsonArray().get(0));
    }

    @Test
    void acceptsTheFrontendInvitationRequest() throws Exception {
        when(qlikUserService.reInvite("user@example.test")).thenReturn(new Invitation());

        HttpRequest request = HttpRequest.newBuilder(endpoint("/api/qlik/user/invite/user@example.test"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{}"))
                .build();
        HttpResponse<Void> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.discarding());

        assertEquals(204, response.statusCode());
    }

    @Test
    void reportsHealthStatusForTheDeploymentProbe() throws Exception {
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(endpoint("/actuator/health")).GET().build(),
                HttpResponse.BodyHandlers.ofString());

        assertEquals(200, response.statusCode());
        assertEquals("UP", JsonParser.parseString(response.body()).getAsJsonObject().get("status").getAsString());
    }

    private URI endpoint(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }
}
