package tech.giro.gtvarejo.credit.domain.facade;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.enums.AmortizationMethod;
import tech.giro.gtvarejo.credit.domain.enums.FareFinancing;
import tech.giro.gtvarejo.credit.domain.enums.GraceCalculation;
import tech.giro.gtvarejo.credit.domain.enums.IofFinancing;
import tech.giro.gtvarejo.credit.domain.enums.IofRateType;
import tech.giro.gtvarejo.credit.domain.enums.LimitIofCalculation;
import tech.giro.gtvarejo.credit.domain.enums.PersonType;
import tech.giro.gtvarejo.credit.domain.enums.TermDaysCalculation;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.LoanSimulatorApiClient;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.LoanSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request.ReverseSimulationRequest;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.ReverseSimulationResponse;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanInstallmentResponse;
import tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response.SimulatedLoanResponse;
import tech.giro.gtvarejo.credit.shared.config.LoanSimulatorProperties;
import tech.giro.gtvarejo.credit.shared.exception.ExternalApiException;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class CreditSimulationFacadeTest extends AbstractUnitTest {

    private static LoanSimulatorProperties buildDefaultProperties() {
        return new LoanSimulatorProperties(
            true,
            "http://localhost:8083",
            "test-key",
            "test-org",
            "gtvarejo",
            "RATE_FORMULA",
            "SIMPLE_INTEREST",
            new LoanSimulatorProperties.Timeout(Duration.ofSeconds(5), Duration.ofSeconds(30)),
            new LoanSimulatorProperties.ConnectionPool(5, Duration.ofMinutes(2))
        );
    }

    @Nested
    class Simulate {

        @Test
        void should_simulate_successfully_with_installments() {
            LoanSimulatorApiClient apiClient = mock(LoanSimulatorApiClient.class);
            LoanSimulatorProperties properties = buildDefaultProperties();
            CreditSimulationFacade facade = new CreditSimulationFacade(apiClient, properties);

            SimulatedLoanInstallmentResponse installment1 = new SimulatedLoanInstallmentResponse(
                1,
                30L,
                LocalDate.now().plusDays(30),
                new BigDecimal("1025.84"),
                new BigDecimal("400.00"),
                new BigDecimal("9374.16"),
                new BigDecimal("625.84"),
                new BigDecimal("25.40"),
                new BigDecimal("0.82"),
                new BigDecimal("0.038")
            );
            SimulatedLoanInstallmentResponse installment2 = new SimulatedLoanInstallmentResponse(
                2,
                30L,
                LocalDate.now().plusDays(60),
                new BigDecimal("1025.84"),
                new BigDecimal("374.97"),
                new BigDecimal("8723.29"),
                new BigDecimal("650.87"),
                new BigDecimal("23.81"),
                new BigDecimal("0.77"),
                new BigDecimal("0.036")
            );

            SimulatedLoanResponse apiResponse = new SimulatedLoanResponse(
                "ref-123",
                12,
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(360),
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
                List.of(installment1, installment2)
            );
            when(apiClient.simulate(any(LoanSimulationRequest.class))).thenReturn(Mono.just(apiResponse));

            SimulationRequestDTO request = new SimulationRequestDTO(
                12,
                new BigDecimal("10000.00")
            );

            StepVerifier.create(facade.simulate(request))
                .assertNext(response -> {
                    assertThat(response.integrationReference()).isEqualTo("ref-123");
                    assertThat(response.numberOfInstallments()).isEqualTo(12);
                    assertThat(response.loanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
                    assertThat(response.installments()).hasSize(2);
                    assertThat(response.installments().get(0).installmentNumber()).isEqualTo(1);
                    assertThat(response.installments().get(0).installmentAmount()).isEqualByComparingTo(new BigDecimal("1025.84"));
                    assertThat(response.installments().get(1).installmentNumber()).isEqualTo(2);
                })
                .verifyComplete();

            ArgumentCaptor<LoanSimulationRequest> captor = ArgumentCaptor.forClass(LoanSimulationRequest.class);
            verify(apiClient).simulate(captor.capture());
            verifyNoMoreInteractions(apiClient);

            LoanSimulationRequest capturedRequest = captor.getValue();
            assertThat(capturedRequest.numberOfInstallments()).isEqualTo(12);
            assertThat(capturedRequest.loanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
            assertThat(capturedRequest.loanMonthlyTax()).isEqualByComparingTo(new BigDecimal("0.04"));
            assertThat(capturedRequest.fareAmount()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(capturedRequest.personType()).isEqualTo(PersonType.INDIVIDUAL);
            assertThat(capturedRequest.iofRateType()).isEqualTo(IofRateType.INDIVIDUAL);
            assertThat(capturedRequest.sourceKey()).isEqualTo("gtvarejo");
            assertThat(capturedRequest.effectiveCostMethod()).isEqualTo("RATE_FORMULA");
            assertThat(capturedRequest.graceInterestMethod()).isEqualTo("SIMPLE_INTEREST");
            assertThat(capturedRequest.calculation().termDaysCalculation()).isEqualTo(TermDaysCalculation.CONTINUOUS_DAYS);
            assertThat(capturedRequest.calculation().graceCalculation()).isEqualTo(GraceCalculation.NO_GRACE);
            assertThat(capturedRequest.calculation().limitIofCalculation()).isEqualTo(LimitIofCalculation.CLOSED_YEAR_365_DAYS);
            assertThat(capturedRequest.calculation().amortizationMethod()).isEqualTo(AmortizationMethod.PRICE);
            assertThat(capturedRequest.financing().iofFinancing()).isEqualTo(IofFinancing.IOF_FINANCED);
            assertThat(capturedRequest.financing().fareFinancing()).isEqualTo(FareFinancing.FARE_FINANCED);
            assertThat(capturedRequest.loanDate()).isEqualTo(LocalDate.now());
            assertThat(capturedRequest.firstInstallmentDueDate()).isEqualTo(LocalDate.now().plusDays(30));
        }

        @Test
        void should_simulate_successfully_with_null_installments() {
            LoanSimulatorApiClient apiClient = mock(LoanSimulatorApiClient.class);
            LoanSimulatorProperties properties = buildDefaultProperties();
            CreditSimulationFacade facade = new CreditSimulationFacade(apiClient, properties);

            SimulatedLoanResponse apiResponse = new SimulatedLoanResponse(
                "ref-123",
                12,
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(360),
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
                null
            );

            ArgumentCaptor<LoanSimulationRequest> captor = ArgumentCaptor.forClass(LoanSimulationRequest.class);
            when(apiClient.simulate(captor.capture())).thenReturn(Mono.just(apiResponse));

            SimulationRequestDTO request = new SimulationRequestDTO(
                12,
                new BigDecimal("10000.00")
            );

            StepVerifier.create(facade.simulate(request))
                .assertNext(response -> {
                    assertThat(response.integrationReference()).isEqualTo("ref-123");
                    assertThat(response.numberOfInstallments()).isEqualTo(12);
                    assertThat(response.loanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
                    assertThat(response.installments()).isEmpty();
                })
                .verifyComplete();

            verify(apiClient).simulate(any(LoanSimulationRequest.class));
            verifyNoMoreInteractions(apiClient);
        }

        @Test
        void should_propagate_error_from_api_client() {
            LoanSimulatorApiClient apiClient = mock(LoanSimulatorApiClient.class);
            LoanSimulatorProperties properties = buildDefaultProperties();
            CreditSimulationFacade facade = new CreditSimulationFacade(apiClient, properties);

            ExternalApiException expectedException = new ExternalApiException("External API error", 422, "{}");
            ArgumentCaptor<LoanSimulationRequest> captor = ArgumentCaptor.forClass(LoanSimulationRequest.class);
            when(apiClient.simulate(captor.capture())).thenReturn(Mono.error(expectedException));

            SimulationRequestDTO request = new SimulationRequestDTO(
                12,
                new BigDecimal("10000.00")
            );

            StepVerifier.create(facade.simulate(request))
                .expectErrorMatches(error -> error == expectedException)
                .verify();

            verify(apiClient).simulate(any(LoanSimulationRequest.class));
            verifyNoMoreInteractions(apiClient);
        }
    }

    @Nested
    class SimulateByInstallment {

        @Test
        void should_simulate_by_installment_successfully_with_installments() {
            LoanSimulatorApiClient apiClient = mock(LoanSimulatorApiClient.class);
            LoanSimulatorProperties properties = buildDefaultProperties();
            CreditSimulationFacade facade = new CreditSimulationFacade(apiClient, properties);

            SimulatedLoanInstallmentResponse installment1 = new SimulatedLoanInstallmentResponse(
                1,
                30L,
                LocalDate.now().plusDays(30),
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
                LocalDate.now(),
                LocalDate.now().plusDays(30),
                LocalDate.now().plusDays(360),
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
                List.of(installment1)
            );

            ReverseSimulationResponse apiResponse = new ReverseSimulationResponse(
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("1025.84"),
                new BigDecimal("0.00"),
                5,
                true,
                simulation
            );
            when(apiClient.simulateByInstallment(any(ReverseSimulationRequest.class))).thenReturn(Mono.just(apiResponse));

            ReverseSimulationRequestDTO request = new ReverseSimulationRequestDTO(
                12,
                new BigDecimal("1025.84")
            );

            StepVerifier.create(facade.simulateByInstallment(request))
                .assertNext(response -> {
                    assertThat(response.loanAmount()).isEqualByComparingTo(new BigDecimal("10000.00"));
                    assertThat(response.targetInstallmentAmount()).isEqualByComparingTo(new BigDecimal("1025.84"));
                    assertThat(response.converged()).isTrue();
                    assertThat(response.iterations()).isEqualTo(5);
                    assertThat(response.simulation()).isNotNull();
                    assertThat(response.simulation().installments()).hasSize(1);
                    assertThat(response.simulation().installments().get(0).installmentNumber()).isEqualTo(1);
                })
                .verifyComplete();

            ArgumentCaptor<ReverseSimulationRequest> captor = ArgumentCaptor.forClass(ReverseSimulationRequest.class);
            verify(apiClient).simulateByInstallment(captor.capture());
            verifyNoMoreInteractions(apiClient);

            ReverseSimulationRequest capturedRequest = captor.getValue();
            assertThat(capturedRequest.numberOfInstallments()).isEqualTo(12);
            assertThat(capturedRequest.targetInstallmentAmount()).isEqualByComparingTo(new BigDecimal("1025.84"));
            assertThat(capturedRequest.loanMonthlyTax()).isEqualByComparingTo(new BigDecimal("0.04"));
            assertThat(capturedRequest.fareAmount()).isEqualByComparingTo(BigDecimal.ZERO);
            assertThat(capturedRequest.personType()).isEqualTo(PersonType.INDIVIDUAL);
            assertThat(capturedRequest.iofRateType()).isEqualTo(IofRateType.INDIVIDUAL);
            assertThat(capturedRequest.sourceKey()).isEqualTo("gtvarejo");
            assertThat(capturedRequest.effectiveCostMethod()).isEqualTo("RATE_FORMULA");
            assertThat(capturedRequest.graceInterestMethod()).isEqualTo("SIMPLE_INTEREST");
            assertThat(capturedRequest.calculation().termDaysCalculation()).isEqualTo(TermDaysCalculation.CONTINUOUS_DAYS);
            assertThat(capturedRequest.calculation().graceCalculation()).isEqualTo(GraceCalculation.NO_GRACE);
            assertThat(capturedRequest.calculation().limitIofCalculation()).isEqualTo(LimitIofCalculation.CLOSED_YEAR_365_DAYS);
            assertThat(capturedRequest.calculation().amortizationMethod()).isEqualTo(AmortizationMethod.PRICE);
            assertThat(capturedRequest.financing().iofFinancing()).isEqualTo(IofFinancing.IOF_FINANCED);
            assertThat(capturedRequest.financing().fareFinancing()).isEqualTo(FareFinancing.FARE_FINANCED);
            assertThat(capturedRequest.loanDate()).isEqualTo(LocalDate.now());
            assertThat(capturedRequest.firstInstallmentDueDate()).isEqualTo(LocalDate.now().plusDays(30));
        }

        @Test
        void should_propagate_error_from_api_client_on_reverse() {
            LoanSimulatorApiClient apiClient = mock(LoanSimulatorApiClient.class);
            LoanSimulatorProperties properties = buildDefaultProperties();
            CreditSimulationFacade facade = new CreditSimulationFacade(apiClient, properties);

            ExternalApiException expectedException = new ExternalApiException("External API error", 500, "{}");
            ArgumentCaptor<ReverseSimulationRequest> captor = ArgumentCaptor.forClass(ReverseSimulationRequest.class);
            when(apiClient.simulateByInstallment(captor.capture())).thenReturn(Mono.error(expectedException));

            ReverseSimulationRequestDTO request = new ReverseSimulationRequestDTO(
                12,
                new BigDecimal("1025.84")
            );

            StepVerifier.create(facade.simulateByInstallment(request))
                .expectErrorMatches(error -> error == expectedException)
                .verify();

            verify(apiClient).simulateByInstallment(any(ReverseSimulationRequest.class));
            verifyNoMoreInteractions(apiClient);
        }
    }
}
