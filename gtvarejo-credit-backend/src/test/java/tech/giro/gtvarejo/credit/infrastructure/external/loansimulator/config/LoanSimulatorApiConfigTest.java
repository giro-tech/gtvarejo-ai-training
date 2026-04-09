package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.config;

import java.time.Duration;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tech.giro.gtvarejo.credit.shared.config.LoanSimulatorProperties;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class LoanSimulatorApiConfigTest extends AbstractUnitTest {

    @Nested
    class LoanSimulatorWebClientBean {

        private MockWebServer mockWebServer;

        @BeforeEach
        void setUpMockWebServer() throws Exception {
            mockWebServer = new MockWebServer();
            mockWebServer.start();
        }

        @AfterEach
        void tearDownMockWebServer() throws Exception {
            if (mockWebServer != null) {
                mockWebServer.shutdown();
            }
        }

        @Test
        void should_create_web_client_with_valid_properties() {
            LoanSimulatorProperties properties = new LoanSimulatorProperties(
                true,
                "http://localhost:8083",
                "test-api-key",
                "test-org",
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST",
                new LoanSimulatorProperties.Timeout(
                    Duration.ofSeconds(5),
                    Duration.ofSeconds(30)
                ),
                new LoanSimulatorProperties.ConnectionPool(5, Duration.ofMinutes(2))
            );

            LoanSimulatorApiConfig config = new LoanSimulatorApiConfig();
            WebClient webClient = config.loanSimulatorWebClient(properties);

            assertThat(webClient).isNotNull();
        }

        @Test
        void should_configure_web_client_with_default_headers() throws Exception {
            String baseUrl = mockWebServer.url("/").toString();

            LoanSimulatorProperties properties = new LoanSimulatorProperties(
                true,
                baseUrl,
                "test-api-key-123",
                "test-org-456",
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST",
                new LoanSimulatorProperties.Timeout(
                    Duration.ofSeconds(5),
                    Duration.ofSeconds(30)
                ),
                new LoanSimulatorProperties.ConnectionPool(5, Duration.ofMinutes(2))
            );

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setBody("{\"message\":\"success\"}")
                .addHeader("Content-Type", "application/json"));

            LoanSimulatorApiConfig config = new LoanSimulatorApiConfig();
            WebClient webClient = config.loanSimulatorWebClient(properties);

            Mono<String> responseMono = webClient.get()
                .uri("/test-endpoint")
                .retrieve()
                .bodyToMono(String.class);

            StepVerifier.create(responseMono)
                .assertNext(response -> assertThat(response).contains("success"))
                .verifyComplete();

            RecordedRequest recordedRequest = mockWebServer.takeRequest();

            assertThat(recordedRequest.getHeader("X-API-Key")).isEqualTo("test-api-key-123");
            assertThat(recordedRequest.getHeader("Organization-Key")).isEqualTo("test-org-456");
            assertThat(recordedRequest.getHeader("Content-Type")).isEqualTo("application/json");
            assertThat(recordedRequest.getHeader("Accept")).isEqualTo("application/json");
        }
    }
}
