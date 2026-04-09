package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PersonalDataDTO(
    @NotBlank @Size(max = 200) String fullName,
    @NotBlank @Pattern(regexp = "\\d{11}") String cpf,
    @NotNull LocalDate birthDate
) {}
