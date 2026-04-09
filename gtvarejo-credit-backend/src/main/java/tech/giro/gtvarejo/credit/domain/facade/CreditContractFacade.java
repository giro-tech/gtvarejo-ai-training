package tech.giro.gtvarejo.credit.domain.facade;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tech.giro.gtvarejo.credit.domain.dto.ContractRequestDTO;
import tech.giro.gtvarejo.credit.domain.dto.ContractResponseDTO;
import tech.giro.gtvarejo.credit.domain.enums.BankDataType;
import tech.giro.gtvarejo.credit.domain.enums.ContractStatus;
import tech.giro.gtvarejo.credit.shared.exception.BusinessValidationException;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class CreditContractFacade {

    private static final Logger log = LoggerFactory.getLogger(CreditContractFacade.class);

    public Mono<ContractResponseDTO> contract(ContractRequestDTO request) {
        return Mono.fromCallable(() -> {
            log.info("Processing credit contract for CPF: {}", maskCpf(request.personalData().cpf()));
            validateBankData(request);

            String contractId = UUID.randomUUID().toString();

            log.info("Credit contract created successfully. contractId={}, installments={}, amount={}",
                contractId,
                request.simulation().numberOfInstallments(),
                request.simulation().loanAmount());

            return new ContractResponseDTO(
                contractId,
                ContractStatus.PENDING,
                "Contrato recebido com sucesso. Aguardando análise.",
                LocalDateTime.now()
            );
        });
    }

    private void validateBankData(ContractRequestDTO request) {
        BankDataType type = request.bankData().type();
        if (type == BankDataType.ACCOUNT && request.bankData().bankAccount() == null) {
            throw new BusinessValidationException("Bank account data is required when type is ACCOUNT", "BANK_ACCOUNT_REQUIRED");
        }
        if (type == BankDataType.PIX && request.bankData().pixData() == null) {
            throw new BusinessValidationException("PIX data is required when type is PIX", "PIX_DATA_REQUIRED");
        }
    }

    private String maskCpf(String cpf) {
        if (cpf == null || cpf.length() < 11) {
            return "***";
        }
        return cpf.substring(0, 3) + "*****" + cpf.substring(8);
    }
}
