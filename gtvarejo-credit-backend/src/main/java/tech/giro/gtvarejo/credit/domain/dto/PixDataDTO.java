package tech.giro.gtvarejo.credit.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tech.giro.gtvarejo.credit.domain.enums.PixKeyType;

public record PixDataDTO(
    @NotNull PixKeyType keyType,
    @NotBlank @Size(max = 200) String keyValue
) {}
