package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.config;

import io.netty.channel.ChannelOption;
import java.time.Duration;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;
import reactor.netty.resources.ConnectionProvider;
import tech.giro.gtvarejo.credit.shared.config.LoanSimulatorProperties;

@Configuration
public class LoanSimulatorApiConfig {

    @Bean
    @Qualifier("loanSimulatorWebClient")
    public WebClient loanSimulatorWebClient(LoanSimulatorProperties properties) {
        ConnectionProvider connectionProvider = ConnectionProvider.builder("loan-simulator")
            .maxIdleTime(properties.connectionPool().keepAlive())
            .maxConnections(properties.connectionPool().maxIdle())
            .build();

        HttpClient httpClient = HttpClient.create(connectionProvider)
            .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (int) properties.timeout().connect().toMillis())
            .responseTimeout(properties.timeout().read());

        return WebClient.builder()
            .baseUrl(properties.baseUrl())
            .clientConnector(new ReactorClientHttpConnector(httpClient))
            .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
            .defaultHeader("X-API-Key", properties.apiKey())
            .defaultHeader("Organization-Key", properties.organizationKey())
            .build();
    }
}
