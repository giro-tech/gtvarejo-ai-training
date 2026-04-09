package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request;

import tech.giro.gtvarejo.credit.domain.enums.AmortizationMethod;
import tech.giro.gtvarejo.credit.domain.enums.GraceCalculation;
import tech.giro.gtvarejo.credit.domain.enums.LimitIofCalculation;
import tech.giro.gtvarejo.credit.domain.enums.TermDaysCalculation;

public record CalculationSettings(
    TermDaysCalculation termDaysCalculation,
    GraceCalculation graceCalculation,
    LimitIofCalculation limitIofCalculation,
    AmortizationMethod amortizationMethod
) {}
