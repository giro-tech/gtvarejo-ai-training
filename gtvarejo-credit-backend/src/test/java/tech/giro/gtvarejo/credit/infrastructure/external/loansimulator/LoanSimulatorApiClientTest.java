package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;
import tech.giro.gtvarejo.credit.domain.enums.AmortizationMethod;
import tech.giro.gtvarejo.credit.domain.enums.FareFinancing;
import tech.giro.gtvarejo.credit.domain.enums.GraceCalculation;
import tech.giro.gtvarejo.credit.domain.enums.IofFinancing;
import tech.giro.gtvarejo.credit.domain.enums.IofRateType;
import tech.giro.gtvarejo.credit.domain.enums.LimitIofCalculation;
import tech.giro.gtvarejo.credit.domain.enums.PersonType;
import tech.giro.gtvarejo.credit.domain.enums.TermDaysCalculation;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.CalculationSettings;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.FinancingSettings;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.LoanSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.ReverseSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.ReverseSimulationResponse;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanInstallmentResponse;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanResponse;
import tech.giro.gtvarejo.credit.shared.exception.ExternalApiException;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class LoanSimulatorApiClientTest extends AbstractUnitTest {

    private MockWebServer mockWebServer;
    private LoanSimulatorApiClient apiClient;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();

        WebClient webClient = WebClient.builder()
            .baseUrl(mockWebServer.url("/").toString())
            .build();

        apiClient = new LoanSimulatorApiClient(webClient);

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Nested
    class Simulate {

        @Test
        void should_simulate_successfully() throws Exception {
            SimulatedLoanInstallmentResponse installment = new SimulatedLoanInstallmentResponse(
                1,
                30L,
                LocalDate.of(2026, 5, 9),
                new BigDecimal("1025.84"),
                new BigDecimal("400.00"),
                new BigDecimal("9374.16"),
                new BigDecimal("625.84"),
                new BigDecimal("25.40"),
                new BigDecimal("0.82"),
                new BigDecimal("0.038")
            );

            SimulatedLoanResponse expectedResponse = new SimulatedLoanResponse(
                "ref-123",
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                LocalDate.of(2027, 4, 9),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                BigDecimal.ZERO,
                new BigDecimal("304.81"),
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("400.00"),
                new BigDecimal("10000.00"),
                new BigDecimal("10304.81"),
                new BigDecimal("12310.12"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225"),
                new BigDecimal("0.000082"),
                new BigDecimal("0.0038"),
                null,
                List.of(installment)
            );
            String json = objectMapper.writeValueAsString(expectedResponse);

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(json));

            LoanSimulationRequest request = new LoanSimulationRequest(
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                new BigDecimal("0.04"),
                new BigDecimal("10000.00"),
                BigDecimal.ZERO,
                PersonType.INDIVIDUAL,
                IofRateType.INDIVIDUAL,
                new CalculationSettings(
                    TermDaysCalculation.CONTINUOUS_DAYS,
                    GraceCalculation.NO_GRACE,
                    LimitIofCalculation.CLOSED_YEAR_365_DAYS,
                    AmortizationMethod.PRICE
                ),
                new FinancingSettings(IofFinancing.IOF_FINANCED, FareFinancing.FARE_FINANCED),
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST"
            );

            StepVerifier.create(apiClient.simulate(request))
                .assertNext(response -> {
                    assertThat(response.integrationReference()).isEqualTo("ref-123");
                    assertThat(response.numberOfInstallments()).isEqualTo(12);
                    assertThat(response.loanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
                    assertThat(response.loanMonthlyTax()).isEqualByComparingTo(new BigDecimal("0.04"));
                    assertThat(response.installments()).hasSize(1);
                    assertThat(response.installments().get(0).installmentNumber()).isEqualTo(1);
                })
                .verifyComplete();

            RecordedRequest recordedRequest = mockWebServer.takeRequest();
            assertThat(recordedRequest.getPath()).isEqualTo("/api/simulations/simulate");
            assertThat(recordedRequest.getMethod()).isEqualTo("POST");
        }

        @Test
        void should_propagate_error_for_4xx_response() {
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(422)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody("{\"error\": \"Invalid request\"}"));

            LoanSimulationRequest request = new LoanSimulationRequest(
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                new BigDecimal("0.04"),
                new BigDecimal("10000.00"),
                BigDecimal.ZERO,
                PersonType.INDIVIDUAL,
                IofRateType.INDIVIDUAL,
                new CalculationSettings(
                    TermDaysCalculation.CONTINUOUS_DAYS,
                    GraceCalculation.NO_GRACE,
                    LimitIofCalculation.CLOSED_YEAR_365_DAYS,
                    AmortizationMethod.PRICE
                ),
                new FinancingSettings(IofFinancing.IOF_FINANCED, FareFinancing.FARE_FINANCED),
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST"
            );

            StepVerifier.create(apiClient.simulate(request))
                .expectErrorMatches(error ->
                    error instanceof ExternalApiException &&
                    error.getMessage().contains("External API returned error") &&
                    ((ExternalApiException) error).getStatusCode() == 422
                )
                .verify();
        }

        @Test
        void should_propagate_error_for_connection_failure() throws IOException {
            mockWebServer.shutdown();

            LoanSimulationRequest request = new LoanSimulationRequest(
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                new BigDecimal("0.04"),
                new BigDecimal("10000.00"),
                BigDecimal.ZERO,
                PersonType.INDIVIDUAL,
                IofRateType.INDIVIDUAL,
                new CalculationSettings(
                    TermDaysCalculation.CONTINUOUS_DAYS,
                    GraceCalculation.NO_GRACE,
                    LimitIofCalculation.CLOSED_YEAR_365_DAYS,
                    AmortizationMethod.PRICE
                ),
                new FinancingSettings(IofFinancing.IOF_FINANCED, FareFinancing.FARE_FINANCED),
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST"
            );

            StepVerifier.create(apiClient.simulate(request))
                .expectErrorMatches(error ->
                    error instanceof ExternalApiException &&
                    error.getMessage().contains("Failed to connect to external API")
                )
                .verify();
        }
    }

    @Nested
    class SimulateByInstallment {

        @Test
        void should_simulate_by_installment_successfully() throws Exception {
            SimulatedLoanInstallmentResponse installment = new SimulatedLoanInstallmentResponse(
                1,
                30L,
                LocalDate.of(2026, 5, 9),
                new BigDecimal("1025.84"),
                new BigDecimal("400.00"),
                new BigDecimal("9374.16"),
                new BigDecimal("625.84"),
                new BigDecimal("25.40"),
                new BigDecimal("0.82"),
                new BigDecimal("0.038")
            );

            SimulatedLoanResponse simulation = new SimulatedLoanResponse(
                "ref-456",
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                LocalDate.of(2027, 4, 9),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                BigDecimal.ZERO,
                new BigDecimal("304.81"),
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("400.00"),
                new BigDecimal("10000.00"),
                new BigDecimal("10304.81"),
                new BigDecimal("12310.12"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225"),
                new BigDecimal("0.000082"),
                new BigDecimal("0.0038"),
                null,
                List.of(installment)
            );

            ReverseSimulationResponse expectedResponse = new ReverseSimulationResponse(
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("1025.84"),
                new BigDecimal("0.00"),
                5,
                true,
                simulation
            );
            String json = objectMapper.writeValueAsString(expectedResponse);

            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(json));

            ReverseSimulationRequest request = new ReverseSimulationRequest(
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                new BigDecimal("0.04"),
                new BigDecimal("1025.84"),
                BigDecimal.ZERO,
                PersonType.INDIVIDUAL,
                IofRateType.INDIVIDUAL,
                new CalculationSettings(
                    TermDaysCalculation.CONTINUOUS_DAYS,
                    GraceCalculation.NO_GRACE,
                    LimitIofCalculation.CLOSED_YEAR_365_DAYS,
                    AmortizationMethod.PRICE
                ),
                new FinancingSettings(IofFinancing.IOF_FINANCED, FareFinancing.FARE_FINANCED),
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST"
            );

            StepVerifier.create(apiClient.simulateByInstallment(request))
                .assertNext(response -> {
                    assertThat(response.loanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
                    assertThat(response.targetInstallmentAmount()).isEqualByComparingTo(new BigDecimal("1025.84"));
                    assertThat(response.converged()).isTrue();
                    assertThat(response.iterations()).isEqualTo(5);
                    assertThat(response.simulation().installments()).hasSize(1);
                    assertThat(response.simulation().installments().get(0).installmentNumber()).isEqualTo(1);
                })
                .verifyComplete();

            RecordedRequest recordedRequest = mockWebServer.takeRequest();
            assertThat(recordedRequest.getPath()).isEqualTo("/api/simulations/simulate-by-installment");
            assertThat(recordedRequest.getMethod()).isEqualTo("POST");
        }

        @Test
        void should_propagate_error_for_5xx_response() {
            mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody("{\"error\": \"Internal server error\"}"));

            ReverseSimulationRequest request = new ReverseSimulationRequest(
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                new BigDecimal("0.04"),
                new BigDecimal("1025.84"),
                BigDecimal.ZERO,
                PersonType.INDIVIDUAL,
                IofRateType.INDIVIDUAL,
                new CalculationSettings(
                    TermDaysCalculation.CONTINUOUS_DAYS,
                    GraceCalculation.NO_GRACE,
                    LimitIofCalculation.CLOSED_YEAR_365_DAYS,
                    AmortizationMethod.PRICE
                ),
                new FinancingSettings(IofFinancing.IOF_FINANCED, FareFinancing.FARE_FINANCED),
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST"
            );

            StepVerifier.create(apiClient.simulateByInstallment(request))
                .expectErrorMatches(error ->
                    error instanceof ExternalApiException &&
                    error.getMessage().contains("External API returned error") &&
                    ((ExternalApiException) error).getStatusCode() == 500
                )
                .verify();
        }

        @Test
        void should_propagate_error_for_connection_failure_on_reverse() throws IOException {
            mockWebServer.shutdown();

            ReverseSimulationRequest request = new ReverseSimulationRequest(
                12,
                LocalDate.of(2026, 4, 9),
                LocalDate.of(2026, 5, 9),
                new BigDecimal("0.04"),
                new BigDecimal("1025.84"),
                BigDecimal.ZERO,
                PersonType.INDIVIDUAL,
                IofRateType.INDIVIDUAL,
                new CalculationSettings(
                    TermDaysCalculation.CONTINUOUS_DAYS,
                    GraceCalculation.NO_GRACE,
                    LimitIofCalculation.CLOSED_YEAR_365_DAYS,
                    AmortizationMethod.PRICE
                ),
                new FinancingSettings(IofFinancing.IOF_FINANCED, FareFinancing.FARE_FINANCED),
                "gtvarejo",
                "RATE_FORMULA",
                "SIMPLE_INTEREST"
            );

            StepVerifier.create(apiClient.simulateByInstallment(request))
                .expectErrorMatches(error ->
                    error instanceof ExternalApiException &&
                    error.getMessage().contains("Failed to connect to external API")
                )
                .verify();
        }
    }
}
