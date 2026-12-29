package config_server;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfigServerApplicationTests {

    @Autowired
    private TestRestTemplate rest;

    @Test
    void servesTheResilienceConfiguration() {
        String body = rest.getForObject("/enrollment-service/default", String.class);
        assertThat(body).contains("resilience4j.retry.configs.default.max-attempts");
    }
}
