package tech.giro.gtvarejo.credit.domain.dto;

import java.math.BigDecimal;

public record ReverseSimulationResponseDTO(
    BigDecimal loanAmount,
    BigDecimal targetInstallmentAmount,
    BigDecimal actualInstallmentAmount,
    BigDecimal convergenceDelta,
    Integer iterations,
    Boolean converged,
    SimulationResponseDTO simulation
) {}
