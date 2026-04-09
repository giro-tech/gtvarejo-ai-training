package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotNull;

public record ContractRequestDTO(
    @Valid @NotNull PersonalDataDTO personalData,
    @Valid @NotNull ContactDataDTO contactData,
    @Valid @NotNull AddressDTO address,
    @Valid @NotNull BankDataDTO bankData,
    @Valid @NotNull SimulationReferenceDTO simulation,
    @NotNull @AssertTrue(message = "Terms must be accepted") Boolean termsAccepted
) {}
