package tech.giro.gtvarejo.credit.infrastructure.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.config.CorsRegistry;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import tech.giro.gtvarejo.credit.shared.config.CorsProperties;

@Configuration
public class CorsConfig implements WebFluxConfigurer {

    private final CorsProperties corsProperties;

    public CorsConfig(CorsProperties corsProperties) {
        this.corsProperties = corsProperties;
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
            .allowedOriginPatterns(corsProperties.allowedOriginPatterns().toArray(String[]::new))
            .allowedMethods(corsProperties.allowedMethods().split(","))
            .allowedHeaders(corsProperties.allowedHeaders().split(","))
            .allowCredentials(corsProperties.allowCredentials())
            .maxAge(corsProperties.maxAge());
    }
}
