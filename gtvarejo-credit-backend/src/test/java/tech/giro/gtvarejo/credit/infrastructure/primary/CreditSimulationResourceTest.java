package tech.giro.gtvarejo.credit.infrastructure.primary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.ReverseSimulationResponseDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationResponseDTO;
import tech.giro.gtvarejo.credit.domain.facade.CreditSimulationFacade;
import tech.giro.gtvarejo.credit.shared.exception.ExternalApiException;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class CreditSimulationResourceTest extends AbstractUnitTest {

    @Nested
    class Simulate {

        @Test
        void should_simulate_successfully() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            SimulationResponseDTO expectedResponse = new SimulationResponseDTO(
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
                List.of()
            );
            when(facade.simulate(any(SimulationRequestDTO.class))).thenReturn(Mono.just(expectedResponse));

            webTestClient.post()
                .uri("/api/credit-simulations/simulate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 12,
                        "loanAmount": 10000.00
                    }
                    """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.integrationReference").isEqualTo("ref-123")
                .jsonPath("$.numberOfInstallments").isEqualTo(12)
                .jsonPath("$.loanAmount").isEqualTo(10000.00);

            verify(facade).simulate(any(SimulationRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_for_invalid_request() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-simulations/simulate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": null,
                        "loanAmount": null
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_for_invalid_number_of_installments() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-simulations/simulate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 0,
                        "loanAmount": 10000.00
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_for_invalid_loan_amount() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-simulations/simulate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 12,
                        "loanAmount": 0.00
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_502_when_facade_throws_external_api_exception() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            ExternalApiException exception = new ExternalApiException("External API error", 422, "{}");
            when(facade.simulate(any(SimulationRequestDTO.class))).thenReturn(Mono.error(exception));

            webTestClient.post()
                .uri("/api/credit-simulations/simulate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 12,
                        "loanAmount": 10000.00
                    }
                    """)
                .exchange()
                .expectStatus().is5xxServerError();

            verify(facade).simulate(any(SimulationRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }
    }

    @Nested
    class SimulateByInstallment {

        @Test
        void should_simulate_by_installment_successfully() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            SimulationResponseDTO simulation = new SimulationResponseDTO(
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
                List.of()
            );

            ReverseSimulationResponseDTO expectedResponse = new ReverseSimulationResponseDTO(
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("1025.84"),
                new BigDecimal("0.00"),
                5,
                true,
                simulation
            );
            when(facade.simulateByInstallment(any(ReverseSimulationRequestDTO.class))).thenReturn(Mono.just(expectedResponse));

            webTestClient.post()
                .uri("/api/credit-simulations/simulate-by-installment")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 12,
                        "targetInstallmentAmount": 1025.84
                    }
                    """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.loanAmount").isEqualTo(10000.00)
                .jsonPath("$.targetInstallmentAmount").isEqualTo(1025.84)
                .jsonPath("$.converged").isEqualTo(true)
                .jsonPath("$.iterations").isEqualTo(5);

            verify(facade).simulateByInstallment(any(ReverseSimulationRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_for_invalid_reverse_request() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-simulations/simulate-by-installment")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": null,
                        "targetInstallmentAmount": null
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_for_invalid_target_installment_amount() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-simulations/simulate-by-installment")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 12,
                        "targetInstallmentAmount": 0.00
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_502_when_facade_throws_external_api_exception() {
            CreditSimulationFacade facade = mock(CreditSimulationFacade.class);
            CreditSimulationResource resource = new CreditSimulationResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            ExternalApiException exception = new ExternalApiException("External API error", 500, "{}");
            when(facade.simulateByInstallment(any(ReverseSimulationRequestDTO.class))).thenReturn(Mono.error(exception));

            webTestClient.post()
                .uri("/api/credit-simulations/simulate-by-installment")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "numberOfInstallments": 12,
                        "targetInstallmentAmount": 1025.84
                    }
                    """)
                .exchange()
                .expectStatus().is5xxServerError();

            verify(facade).simulateByInstallment(any(ReverseSimulationRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }
    }
}
