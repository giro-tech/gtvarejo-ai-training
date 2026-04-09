package tech.giro.gtvarejo.credit.shared.config;

import java.time.Duration;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class LoanSimulatorPropertiesTest extends AbstractUnitTest {

    @Nested
    class Construction {

        @Test
        void should_create_properties_with_all_fields() {
            LoanSimulatorProperties.Timeout timeout = new LoanSimulatorProperties.Timeout(
                Duration.ofSeconds(5),
                Duration.ofSeconds(30)
            );

            LoanSimulatorProperties.ConnectionPool connectionPool = new LoanSimulatorProperties.ConnectionPool(
                5,
                Duration.ofMinutes(2)
            );

            LoanSimulatorProperties properties = new LoanSimulatorProperties(
                true,
                "http://localhost:8083",
                "test-api-key",
                "test-org",
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST",
                timeout,
                connectionPool
            );

            assertThat(properties.enabled()).isTrue();
            assertThat(properties.baseUrl()).isEqualTo("http://localhost:8083");
            assertThat(properties.apiKey()).isEqualTo("test-api-key");
            assertThat(properties.organizationKey()).isEqualTo("test-org");
            assertThat(properties.sourceKey()).isEqualTo("gtvarejo");
            assertThat(properties.effectiveCostMethod()).isEqualTo("RATE_FORMULA");
            assertThat(properties.graceInterestMethod()).isEqualTo("SIMPLE_INTEREST");
            assertThat(properties.timeout()).isEqualTo(timeout);
            assertThat(properties.connectionPool()).isEqualTo(connectionPool);
        }

        @Test
        void should_create_timeout_with_all_fields() {
            LoanSimulatorProperties.Timeout timeout = new LoanSimulatorProperties.Timeout(
                Duration.ofSeconds(5),
                Duration.ofSeconds(30)
            );

            assertThat(timeout.connect()).isEqualTo(Duration.ofSeconds(5));
            assertThat(timeout.read()).isEqualTo(Duration.ofSeconds(30));
        }

        @Test
        void should_create_connection_pool_with_all_fields() {
            LoanSimulatorProperties.ConnectionPool connectionPool = new LoanSimulatorProperties.ConnectionPool(
                5,
                Duration.ofMinutes(2)
            );

            assertThat(connectionPool.maxIdle()).isEqualTo(5);
            assertThat(connectionPool.keepAlive()).isEqualTo(Duration.ofMinutes(2));
        }
    }
}
