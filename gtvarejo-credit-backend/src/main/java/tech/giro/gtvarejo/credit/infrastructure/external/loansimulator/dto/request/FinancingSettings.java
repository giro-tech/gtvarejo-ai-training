package tech.giro.gtvarejo.credit.infrastructure.external.loansimulator.dto.request;

import tech.giro.gtvarejo.credit.domain.enums.FareFinancing;
import tech.giro.gtvarejo.credit.domain.enums.IofFinancing;

public record FinancingSettings(
    IofFinancing iofFinancing,
    FareFinancing fareFinancing
) {}
