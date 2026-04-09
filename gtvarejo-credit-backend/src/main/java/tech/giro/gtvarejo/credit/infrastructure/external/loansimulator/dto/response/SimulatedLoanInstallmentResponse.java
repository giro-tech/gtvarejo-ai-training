package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SimulatedLoanInstallmentResponse(
    Integer installmentNumber,
    Long termDays,
    LocalDate dueDate,
    BigDecimal installmentAmount,
    BigDecimal taxAmount,
    BigDecimal outstandingBalance,
    BigDecimal amortizedCapital,
    BigDecimal iofAmount,
    BigDecimal dailyIofAmount,
    BigDecimal additionalIofAmount
) {}
