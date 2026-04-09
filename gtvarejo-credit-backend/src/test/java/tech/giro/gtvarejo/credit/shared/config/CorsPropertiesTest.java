package tech.giro.gtvarejo.credit.shared.config;

import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class CorsPropertiesTest extends AbstractUnitTest {

    @Nested
    class Construction {

        @Test
        void should_create_properties_with_all_fields() {
            CorsProperties properties = new CorsProperties(
                List.of("http://localhost:*", "http://127.0.0.1:*"),
                "GET,POST,PUT,DELETE,OPTIONS",
                "*",
                true,
                1800L
            );

            assertThat(properties.allowedOriginPatterns()).containsExactly("http://localhost:*", "http://127.0.0.1:*");
            assertThat(properties.allowedMethods()).isEqualTo("GET,POST,PUT,DELETE,OPTIONS");
            assertThat(properties.allowedHeaders()).isEqualTo("*");
            assertThat(properties.allowCredentials()).isTrue();
            assertThat(properties.maxAge()).isEqualTo(1800L);
        }
    }
}
