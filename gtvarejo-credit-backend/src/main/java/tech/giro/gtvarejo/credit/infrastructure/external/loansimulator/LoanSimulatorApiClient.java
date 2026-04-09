package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.LoanSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.ReverseSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.ReverseSimulationResponse;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanResponse;
import tech.giro.gtvarejo.credit.shared.exception.ExternalApiException;

@Component
public class LoanSimulatorApiClient {

    private static final Logger log = LoggerFactory.getLogger(LoanSimulatorApiClient.class);
    private static final String SIMULATE_PATH = "/api/simulations/simulate";
    private static final String SIMULATE_BY_INSTALLMENT_PATH = "/api/simulations/simulate-by-installment";

    private final WebClient webClient;

    public LoanSimulatorApiClient(@Qualifier("loanSimulatorWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    public Mono<SimulatedLoanResponse> simulate(LoanSimulationRequest request) {
        log.info("Calling external API: POST {}", SIMULATE_PATH);
        return webClient.post()
            .uri(SIMULATE_PATH)
            .bodyValue(request)
            .retrieve()
            .bodyToMono(SimulatedLoanResponse.class)
            .switchIfEmpty(Mono.error(new ExternalApiException("External API returned empty response for simulation", 0, null)))
            .onErrorMap(WebClientResponseException.class, ex ->
                new ExternalApiException(
                    "External API returned error: " + ex.getStatusCode(),
                    ex.getStatusCode().value(),
                    ex.getResponseBodyAsString()
                )
            )
            .onErrorMap(WebClientRequestException.class, ex ->
                new ExternalApiException("Failed to connect to external API", ex)
            );
    }

    public Mono<ReverseSimulationResponse> simulateByInstallment(ReverseSimulationRequest request) {
        log.info("Calling external API: POST {}", SIMULATE_BY_INSTALLMENT_PATH);
        return webClient.post()
            .uri(SIMULATE_BY_INSTALLMENT_PATH)
            .bodyValue(request)
            .retrieve()
            .bodyToMono(ReverseSimulationResponse.class)
            .switchIfEmpty(Mono.error(new ExternalApiException("External API returned empty response for reverse simulation", 0, null)))
            .onErrorMap(WebClientResponseException.class, ex ->
                new ExternalApiException(
                    "External API returned error: " + ex.getStatusCode(),
                    ex.getStatusCode().value(),
                    ex.getResponseBodyAsString()
                )
            )
            .onErrorMap(WebClientRequestException.class, ex ->
                new ExternalApiException("Failed to connect to external API", ex)
            );
    }
}
