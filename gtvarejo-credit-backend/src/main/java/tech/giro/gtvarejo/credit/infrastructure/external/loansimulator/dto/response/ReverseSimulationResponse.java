package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.response;

import java.math.BigDecimal;

public record ReverseSimulationResponse(
    BigDecimal loanAmount,
    BigDecimal targetInstallmentAmount,
    BigDecimal actualInstallmentAmount,
    BigDecimal convergenceDelta,
    Integer iterations,
    Boolean converged,
    SimulatedLoanResponse simulation
) {}
