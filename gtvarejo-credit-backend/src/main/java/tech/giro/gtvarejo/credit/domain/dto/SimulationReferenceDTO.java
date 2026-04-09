package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SimulationReferenceDTO(
    String integrationReference,
    @NotNull @Min(1) @Max(99) Integer numberOfInstallments,
    @NotNull @DecimalMin("0.01") BigDecimal loanAmount,
    @NotNull @DecimalMin("0.01") BigDecimal firstInstallmentAmount,
    @NotNull @DecimalMin("0.01") BigDecimal debitAmount,
    @NotNull BigDecimal loanMonthlyTax,
    @NotNull BigDecimal loanYearlyTax,
    @NotNull BigDecimal iofAmount,
    @NotNull BigDecimal effectiveMonthlyCost,
    @NotNull BigDecimal effectiveYearlyCost
) {}
