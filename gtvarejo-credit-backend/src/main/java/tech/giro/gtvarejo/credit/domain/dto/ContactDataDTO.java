package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactDataDTO(
    @NotBlank @Email @Size(max = 200) String email,
    @NotBlank @Pattern(regexp = "\\d{10,11}") String phone
) {}
