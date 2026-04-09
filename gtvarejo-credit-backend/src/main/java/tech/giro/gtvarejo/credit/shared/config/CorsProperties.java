package tech.giro.gtvarejo.credit.shared.config;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "application.cors")
public record CorsProperties(
    List<String> allowedOriginPatterns,
    String allowedMethods,
    String allowedHeaders,
    boolean allowCredentials,
    long maxAge
) {}
