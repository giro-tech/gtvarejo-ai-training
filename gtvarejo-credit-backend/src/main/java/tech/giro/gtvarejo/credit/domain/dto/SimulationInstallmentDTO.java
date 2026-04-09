package tech.giro.gtvarejo.credit.domain.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SimulationInstallmentDTO(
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
