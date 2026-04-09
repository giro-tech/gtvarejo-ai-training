package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import tech.giro.gtvarejo.credit.domain.enums.IofRateType;
import tech.giro.gtvarejo.credit.domain.enums.PersonType;

public record ReverseSimulationRequest(
    Integer numberOfInstallments,
    LocalDate loanDate,
    LocalDate firstInstallmentDueDate,
    BigDecimal loanMonthlyTax,
    BigDecimal targetInstallmentAmount,
    BigDecimal fareAmount,
    PersonType personType,
    IofRateType iofRateType,
    CalculationSettings calculation,
    FinancingSettings financing,
    String sourceKey,
    String effectiveCostMethod,
    String graceInterestMethod
) {}
