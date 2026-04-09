package tech.giro.gtvarejo.credit.infrastructure.primary;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.domain.dto.ContractRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.ContractResponseDTO;
import tech.giro.gtvarejo.credit.domain.enums.ContractStatus;
import tech.giro.gtvarejo.credit.domain.facade.CreditContractFacade;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class CreditContractResourceTest extends AbstractUnitTest {

    @Nested
    class Create {

        @Test
        void should_create_contract_successfully_with_bank_account() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            ContractResponseDTO expectedResponse = new ContractResponseDTO(
                "contract-123",
                ContractStatus.PENDING,
                "Contrato recebido com sucesso. Aguardando análise.",
                LocalDateTime.of(2026, 4, 9, 10, 30)
            );
            when(facade.contract(any(ContractRequestDTO.class))).thenReturn(Mono.just(expectedResponse));

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "João da Silva",
                            "cpf": "12345678901",
                            "birthDate": "1990-01-15"
                        },
                        "contactData": {
                            "email": "joao@email.com",
                            "phone": "11987654321"
                        },
                        "address": {
                            "street": "Rua das Flores",
                            "number": "123",
                            "complement": "Apto 45",
                            "neighborhood": "Centro",
                            "city": "São Paulo",
                            "state": "SP"
                        },
                        "bankData": {
                            "type": "ACCOUNT",
                            "bankAccount": {
                                "agency": "0001",
                                "accountNumber": "123456",
                                "accountDigit": "78",
                                "accountType": "CHECKING",
                                "bankCode": "001"
                            }
                        },
                        "simulation": {
                            "integrationReference": "ref-123",
                            "numberOfInstallments": 12,
                            "loanAmount": 10000.00,
                            "firstInstallmentAmount": 1025.84,
                            "debitAmount": 12310.12,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 304.81,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": true
                    }
                    """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.contractId").isEqualTo("contract-123")
                .jsonPath("$.status").isEqualTo("PENDING")
                .jsonPath("$.message").isEqualTo("Contrato recebido com sucesso. Aguardando análise.");

            verify(facade).contract(any(ContractRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_create_contract_successfully_with_pix() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            ContractResponseDTO expectedResponse = new ContractResponseDTO(
                "contract-456",
                ContractStatus.PENDING,
                "Contrato recebido com sucesso. Aguardando análise.",
                LocalDateTime.of(2026, 4, 9, 10, 30)
            );
            when(facade.contract(any(ContractRequestDTO.class))).thenReturn(Mono.just(expectedResponse));

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "Maria Santos",
                            "cpf": "98765432109",
                            "birthDate": "1985-06-20"
                        },
                        "contactData": {
                            "email": "maria@email.com",
                            "phone": "11976543210"
                        },
                        "address": {
                            "street": "Av Principal",
                            "number": "456",
                            "neighborhood": "Jardim",
                            "city": "Rio de Janeiro",
                            "state": "RJ"
                        },
                        "bankData": {
                            "type": "PIX",
                            "pixData": {
                                "keyType": "EMAIL",
                                "keyValue": "maria@email.com"
                            }
                        },
                        "simulation": {
                            "integrationReference": "ref-456",
                            "numberOfInstallments": 24,
                            "loanAmount": 5000.00,
                            "firstInstallmentAmount": 300.50,
                            "debitAmount": 7212.00,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 152.41,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": true
                    }
                    """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.contractId").isEqualTo("contract-456")
                .jsonPath("$.status").isEqualTo("PENDING");

            verify(facade).contract(any(ContractRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_when_missing_required_fields() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": null,
                        "contactData": null,
                        "address": null,
                        "bankData": null,
                        "simulation": null,
                        "termsAccepted": null
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_when_invalid_cpf_format() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "João da Silva",
                            "cpf": "123",
                            "birthDate": "1990-01-15"
                        },
                        "contactData": {
                            "email": "joao@email.com",
                            "phone": "11987654321"
                        },
                        "address": {
                            "street": "Rua das Flores",
                            "number": "123",
                            "neighborhood": "Centro",
                            "city": "São Paulo",
                            "state": "SP"
                        },
                        "bankData": {
                            "type": "ACCOUNT",
                            "bankAccount": {
                                "agency": "0001",
                                "accountNumber": "123456",
                                "accountDigit": "78",
                                "accountType": "CHECKING",
                                "bankCode": "001"
                            }
                        },
                        "simulation": {
                            "numberOfInstallments": 12,
                            "loanAmount": 10000.00,
                            "firstInstallmentAmount": 1025.84,
                            "debitAmount": 12310.12,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 304.81,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": true
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_when_terms_not_accepted() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "João da Silva",
                            "cpf": "12345678901",
                            "birthDate": "1990-01-15"
                        },
                        "contactData": {
                            "email": "joao@email.com",
                            "phone": "11987654321"
                        },
                        "address": {
                            "street": "Rua das Flores",
                            "number": "123",
                            "neighborhood": "Centro",
                            "city": "São Paulo",
                            "state": "SP"
                        },
                        "bankData": {
                            "type": "ACCOUNT",
                            "bankAccount": {
                                "agency": "0001",
                                "accountNumber": "123456",
                                "accountDigit": "78",
                                "accountType": "CHECKING",
                                "bankCode": "001"
                            }
                        },
                        "simulation": {
                            "numberOfInstallments": 12,
                            "loanAmount": 10000.00,
                            "firstInstallmentAmount": 1025.84,
                            "debitAmount": 12310.12,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 304.81,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": false
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_when_invalid_email() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "João da Silva",
                            "cpf": "12345678901",
                            "birthDate": "1990-01-15"
                        },
                        "contactData": {
                            "email": "invalid-email",
                            "phone": "11987654321"
                        },
                        "address": {
                            "street": "Rua das Flores",
                            "number": "123",
                            "neighborhood": "Centro",
                            "city": "São Paulo",
                            "state": "SP"
                        },
                        "bankData": {
                            "type": "ACCOUNT",
                            "bankAccount": {
                                "agency": "0001",
                                "accountNumber": "123456",
                                "accountDigit": "78",
                                "accountType": "CHECKING",
                                "bankCode": "001"
                            }
                        },
                        "simulation": {
                            "numberOfInstallments": 12,
                            "loanAmount": 10000.00,
                            "firstInstallmentAmount": 1025.84,
                            "debitAmount": 12310.12,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 304.81,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": true
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_return_400_when_invalid_installments() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "João da Silva",
                            "cpf": "12345678901",
                            "birthDate": "1990-01-15"
                        },
                        "contactData": {
                            "email": "joao@email.com",
                            "phone": "11987654321"
                        },
                        "address": {
                            "street": "Rua das Flores",
                            "number": "123",
                            "neighborhood": "Centro",
                            "city": "São Paulo",
                            "state": "SP"
                        },
                        "bankData": {
                            "type": "ACCOUNT",
                            "bankAccount": {
                                "agency": "0001",
                                "accountNumber": "123456",
                                "accountDigit": "78",
                                "accountType": "CHECKING",
                                "bankCode": "001"
                            }
                        },
                        "simulation": {
                            "numberOfInstallments": 0,
                            "loanAmount": 10000.00,
                            "firstInstallmentAmount": 1025.84,
                            "debitAmount": 12310.12,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 304.81,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": true
                    }
                    """)
                .exchange()
                .expectStatus().isBadRequest();

            verifyNoMoreInteractions(facade);
        }

        @Test
        void should_propagate_facade_error() {
            CreditContractFacade facade = mock(CreditContractFacade.class);
            CreditContractResource resource = new CreditContractResource(facade);
            WebTestClient webTestClient = WebTestClient.bindToController(resource).build();

            IllegalArgumentException exception = new IllegalArgumentException("Bank account data is required when type is ACCOUNT");
            when(facade.contract(any(ContractRequestDTO.class))).thenReturn(Mono.error(exception));

            webTestClient.post()
                .uri("/api/credit-contracts")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                    {
                        "personalData": {
                            "fullName": "João da Silva",
                            "cpf": "12345678901",
                            "birthDate": "1990-01-15"
                        },
                        "contactData": {
                            "email": "joao@email.com",
                            "phone": "11987654321"
                        },
                        "address": {
                            "street": "Rua das Flores",
                            "number": "123",
                            "neighborhood": "Centro",
                            "city": "São Paulo",
                            "state": "SP"
                        },
                        "bankData": {
                            "type": "ACCOUNT",
                            "bankAccount": null
                        },
                        "simulation": {
                            "numberOfInstallments": 12,
                            "loanAmount": 10000.00,
                            "firstInstallmentAmount": 1025.84,
                            "debitAmount": 12310.12,
                            "loanMonthlyTax": 0.04,
                            "loanYearlyTax": 0.6010,
                            "iofAmount": 304.81,
                            "effectiveMonthlyCost": 0.0410,
                            "effectiveYearlyCost": 0.6225
                        },
                        "termsAccepted": true
                    }
                    """)
                .exchange()
                .expectStatus().is5xxServerError();

            verify(facade).contract(any(ContractRequestDTO.class));
            verifyNoMoreInteractions(facade);
        }
    }
}
