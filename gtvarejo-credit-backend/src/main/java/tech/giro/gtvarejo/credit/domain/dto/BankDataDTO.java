package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import tech.giro.gtvarejo.credit.domain.enums.BankDataType;

public record BankDataDTO(
    @NotNull BankDataType type,
    @Valid BankAccountDTO bankAccount,
    @Valid PixDataDTO pixData
) {}
