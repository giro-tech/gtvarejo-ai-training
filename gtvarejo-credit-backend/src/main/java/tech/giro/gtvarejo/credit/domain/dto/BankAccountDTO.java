package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tech.giro.gtvarejo.credit.domain.enums.BankAccountType;

public record BankAccountDTO(
    @NotBlank @Size(max = 10) String agency,
    @NotBlank @Size(max = 20) String accountNumber,
    @NotBlank @Size(max = 2) String accountDigit,
    @NotNull BankAccountType accountType,
    @NotBlank @Size(max = 10) String bankCode
) {}
