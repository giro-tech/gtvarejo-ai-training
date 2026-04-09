package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SimulatedLoanResponse(
    String integrationReference,
    Integer numberOfInstallments,
    LocalDate loanDate,
    LocalDate firstInstallmentDueDate,
    LocalDate lastInstallmentDueDate,
    BigDecimal loanMonthlyTax,
    BigDecimal loanYearlyTax,
    BigDecimal fareAmount,
    BigDecimal iofAmount,
    BigDecimal loanAmount,
    BigDecimal firstInstallmentAmount,
    BigDecimal taxesAmount,
    BigDecimal disbursementAmount,
    BigDecimal financedAmount,
    BigDecimal debitAmount,
    BigDecimal effectiveMonthlyCost,
    BigDecimal effectiveYearlyCost,
    BigDecimal dailyIof,
    BigDecimal additionalIof,
    BigDecimal limitTaxableIofAmount,
    List<SimulatedLoanInstallmentResponse> installments
) {}
