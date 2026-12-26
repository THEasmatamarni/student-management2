package api_gateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.reactive.server.WebTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
class ApiGatewayApplicationTests {

    @Autowired
    private WebTestClient client;

    @Test
    void refusesAnonymousRequests() {
        client.get().uri("/api/students").exchange().expectStatus().isUnauthorized();
    }

    @Test
    void acceptsValidCredentials() {
        client.get().uri("/api/platform/me")
                .headers(headers -> headers.setBasicAuth("admin", "admin123"))
                .exchange()
                .expectStatus().isOk()
                .expectBody().jsonPath("$.username").isEqualTo("admin");
    }

    @Test
    void readerCannotWrite() {
        client.post().uri("/api/students")
                .headers(headers -> headers.setBasicAuth("lecteur", "lecteur123"))
                .exchange()
                .expectStatus().isForbidden();
    }
}
