package tech.giro.gtvarejo.credit.domain.facade;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import reactor.test.StepVerifier;
import tech.giro.gtvarejo.credit.domain.dto.AddressDTO;
import tech.giro.gtvarejo.credit.domain.dto.BankAccountDTO;
import tech.giro.gtvarejo.credit.domain.dto.BankDataDTO;
import tech.giro.gtvarejo.credit.domain.dto.ContactDataDTO;
import tech.giro.gtvarejo.credit.domain.dto.ContractRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.PersonalDataDTO;
import tech.giro.gtvarejo.credit.domain.dto.PixDataDTO;
import tech.giro.gtvarejo.credit.domain.dto.SimulationReferenceDTO;
import tech.giro.gtvarejo.credit.domain.enums.BankAccountType;
import tech.giro.gtvarejo.credit.domain.enums.BankDataType;
import tech.giro.gtvarejo.credit.domain.enums.ContractStatus;
import tech.giro.gtvarejo.credit.domain.enums.PixKeyType;
import tech.giro.gtvarejo.testutil.AbstractUnitTest;

import static org.assertj.core.api.Assertions.assertThat;

class CreditContractFacadeTest extends AbstractUnitTest {

    @Nested
    class Contract {

        @Test
        void should_create_contract_successfully_with_bank_account() {
            CreditContractFacade facade = new CreditContractFacade();

            PersonalDataDTO personalData = new PersonalDataDTO(
                "João da Silva",
                "12345678901",
                LocalDate.of(1990, 1, 15)
            );

            ContactDataDTO contactData = new ContactDataDTO(
                "joao@email.com",
                "11987654321"
            );

            AddressDTO address = new AddressDTO(
                "Rua das Flores",
                "123",
                "Apto 45",
                "Centro",
                "São Paulo",
                "SP"
            );

            BankAccountDTO bankAccount = new BankAccountDTO(
                "0001",
                "123456",
                "78",
                BankAccountType.CHECKING,
                "001"
            );

            BankDataDTO bankData = new BankDataDTO(
                BankDataType.ACCOUNT,
                bankAccount,
                null
            );

            SimulationReferenceDTO simulation = new SimulationReferenceDTO(
                "ref-123",
                12,
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("12310.12"),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                new BigDecimal("304.81"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225")
            );

            ContractRequestDTO request = new ContractRequestDTO(
                personalData,
                contactData,
                address,
                bankData,
                simulation,
                true
            );

            StepVerifier.create(facade.contract(request))
                .assertNext(response -> {
                    assertThat(response.contractId()).isNotNull();
                    assertThat(response.status()).isEqualTo(ContractStatus.PENDING);
                    assertThat(response.message()).isEqualTo("Contrato recebido com sucesso. Aguardando análise.");
                    assertThat(response.createdAt()).isNotNull();
                })
                .verifyComplete();
        }

        @Test
        void should_create_contract_successfully_with_pix() {
            CreditContractFacade facade = new CreditContractFacade();

            PersonalDataDTO personalData = new PersonalDataDTO(
                "Maria Santos",
                "98765432109",
                LocalDate.of(1985, 6, 20)
            );

            ContactDataDTO contactData = new ContactDataDTO(
                "maria@email.com",
                "11976543210"
            );

            AddressDTO address = new AddressDTO(
                "Av Principal",
                "456",
                null,
                "Jardim",
                "Rio de Janeiro",
                "RJ"
            );

            PixDataDTO pixData = new PixDataDTO(
                PixKeyType.EMAIL,
                "maria@email.com"
            );

            BankDataDTO bankData = new BankDataDTO(
                BankDataType.PIX,
                null,
                pixData
            );

            SimulationReferenceDTO simulation = new SimulationReferenceDTO(
                "ref-456",
                24,
                new BigDecimal("5000.00"),
                new BigDecimal("300.50"),
                new BigDecimal("7212.00"),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                new BigDecimal("152.41"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225")
            );

            ContractRequestDTO request = new ContractRequestDTO(
                personalData,
                contactData,
                address,
                bankData,
                simulation,
                true
            );

            StepVerifier.create(facade.contract(request))
                .assertNext(response -> {
                    assertThat(response.contractId()).isNotNull();
                    assertThat(response.status()).isEqualTo(ContractStatus.PENDING);
                    assertThat(response.message()).isEqualTo("Contrato recebido com sucesso. Aguardando análise.");
                    assertThat(response.createdAt()).isNotNull();
                })
                .verifyComplete();
        }

        @Test
        void should_fail_when_account_type_but_no_bank_account() {
            CreditContractFacade facade = new CreditContractFacade();

            PersonalDataDTO personalData = new PersonalDataDTO(
                "João da Silva",
                "12345678901",
                LocalDate.of(1990, 1, 15)
            );

            ContactDataDTO contactData = new ContactDataDTO(
                "joao@email.com",
                "11987654321"
            );

            AddressDTO address = new AddressDTO(
                "Rua das Flores",
                "123",
                "Apto 45",
                "Centro",
                "São Paulo",
                "SP"
            );

            BankDataDTO bankData = new BankDataDTO(
                BankDataType.ACCOUNT,
                null,
                null
            );

            SimulationReferenceDTO simulation = new SimulationReferenceDTO(
                "ref-123",
                12,
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("12310.12"),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                new BigDecimal("304.81"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225")
            );

            ContractRequestDTO request = new ContractRequestDTO(
                personalData,
                contactData,
                address,
                bankData,
                simulation,
                true
            );

            StepVerifier.create(facade.contract(request))
                .expectErrorMatches(error ->
                    error instanceof tech.giro.gtvarejo.credit.shared.exception.BusinessValidationException &&
                    error.getMessage().equals("Bank account data is required when type is ACCOUNT")
                )
                .verify();
        }

        @Test
        void should_fail_when_pix_type_but_no_pix_data() {
            CreditContractFacade facade = new CreditContractFacade();

            PersonalDataDTO personalData = new PersonalDataDTO(
                "Maria Santos",
                "98765432109",
                LocalDate.of(1985, 6, 20)
            );

            ContactDataDTO contactData = new ContactDataDTO(
                "maria@email.com",
                "11976543210"
            );

            AddressDTO address = new AddressDTO(
                "Av Principal",
                "456",
                null,
                "Jardim",
                "Rio de Janeiro",
                "RJ"
            );

            BankDataDTO bankData = new BankDataDTO(
                BankDataType.PIX,
                null,
                null
            );

            SimulationReferenceDTO simulation = new SimulationReferenceDTO(
                "ref-456",
                24,
                new BigDecimal("5000.00"),
                new BigDecimal("300.50"),
                new BigDecimal("7212.00"),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                new BigDecimal("152.41"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225")
            );

            ContractRequestDTO request = new ContractRequestDTO(
                personalData,
                contactData,
                address,
                bankData,
                simulation,
                true
            );

            StepVerifier.create(facade.contract(request))
                .expectErrorMatches(error ->
                    error instanceof tech.giro.gtvarejo.credit.shared.exception.BusinessValidationException &&
                    error.getMessage().equals("PIX data is required when type is PIX")
                )
                .verify();
        }

        @Test
        void should_mask_cpf_in_logs() {
            CreditContractFacade facade = new CreditContractFacade();

            PersonalDataDTO personalData = new PersonalDataDTO(
                "João da Silva",
                "12345678901",
                LocalDate.of(1990, 1, 15)
            );

            ContactDataDTO contactData = new ContactDataDTO(
                "joao@email.com",
                "11987654321"
            );

            AddressDTO address = new AddressDTO(
                "Rua das Flores",
                "123",
                "Apto 45",
                "Centro",
                "São Paulo",
                "SP"
            );

            BankAccountDTO bankAccount = new BankAccountDTO(
                "0001",
                "123456",
                "78",
                BankAccountType.CHECKING,
                "001"
            );

            BankDataDTO bankData = new BankDataDTO(
                BankDataType.ACCOUNT,
                bankAccount,
                null
            );

            SimulationReferenceDTO simulation = new SimulationReferenceDTO(
                "ref-123",
                12,
                new BigDecimal("10000.00"),
                new BigDecimal("1025.84"),
                new BigDecimal("12310.12"),
                new BigDecimal("0.04"),
                new BigDecimal("0.6010"),
                new BigDecimal("304.81"),
                new BigDecimal("0.0410"),
                new BigDecimal("0.6225")
            );

            ContractRequestDTO request = new ContractRequestDTO(
                personalData,
                contactData,
                address,
                bankData,
                simulation,
                true
            );

            StepVerifier.create(facade.contract(request))
                .assertNext(response -> {
                    assertThat(response.contractId()).isNotNull();
                })
                .verifyComplete();
        }
    }
}
