package tech.giro.gtvarejo.credit.shared.config;

import jakarta.validation.constraints.NotBlank;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "loan-simulator.api")
@Validated
public record LoanSimulatorProperties(
    boolean enabled,
    @NotBlank String baseUrl,
    @NotBlank String apiKey,
    @NotBlank String organizationKey,
    @NotBlank String sourceKey,
    @NotBlank String effectiveCostMethod,
    @NotBlank String graceInterestMethod,
    Timeout timeout,
    ConnectionPool connectionPool
) {
    public record Timeout(Duration connect, Duration read) {}
    public record ConnectionPool(int maxIdle, Duration keepAlive) {}
}
