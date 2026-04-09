package tech.giro.gtvarejo.credit.domain.dto;

import tech.giro.gtvarejo.credit.domain.enums.ContractStatus;
import java.time.LocalDateTime;

public record ContractResponseDTO(
    String contractId,
    ContractStatus status,
    String message,
    LocalDateTime createdAt
) {}
