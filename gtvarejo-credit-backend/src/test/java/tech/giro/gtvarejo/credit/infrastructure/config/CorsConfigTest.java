package tech.giro.gtvarejo.credit.infrastructure.config;

import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.config.CorsRegistration;
import org.springframework.web.reactive.config.CorsRegistry;
import tech.giro.gtvarejo.credit.shared.config.CorsProperties;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CorsConfigTest extends AbstractUnitTest {

    @Nested
    class AddCorsMappings {

        @Test
        void should_configure_cors_with_properties() {
            CorsProperties properties = new CorsProperties(
                List.of("http://localhost:*", "http://127.0.0.1:*"),
                "GET,POST,PUT,DELETE,OPTIONS",
                "*",
                true,
                1800L
            );

            CorsConfig corsConfig = new CorsConfig(properties);
            CorsRegistry registry = mock(CorsRegistry.class);
            CorsRegistration registration = mock(CorsRegistration.class);

            when(registry.addMapping(anyString())).thenReturn(registration);
            when(registration.allowedOriginPatterns(properties.allowedOriginPatterns().toArray(new String[0]))).thenReturn(registration);
            when(registration.allowedMethods(properties.allowedMethods().split(","))).thenReturn(registration);
            when(registration.allowedHeaders(properties.allowedHeaders().split(","))).thenReturn(registration);
            when(registration.allowCredentials(properties.allowCredentials())).thenReturn(registration);
            when(registration.maxAge(properties.maxAge())).thenReturn(registration);

            corsConfig.addCorsMappings(registry);

            verify(registry).addMapping("/api/**");
            verify(registration).allowedOriginPatterns(properties.allowedOriginPatterns().toArray(new String[0]));
            verify(registration).allowedMethods(properties.allowedMethods().split(","));
            verify(registration).allowedHeaders(properties.allowedHeaders().split(","));
            verify(registration).allowCredentials(properties.allowCredentials());
            verify(registration).maxAge(properties.maxAge());
        }
    }
}
