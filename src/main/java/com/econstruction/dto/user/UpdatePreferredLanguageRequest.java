package com.econstruction.dto.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdatePreferredLanguageRequest(
        @NotBlank(message = "{validation.preferred-language.invalid}")
        @Pattern(
                regexp = "^(fr|ar)$",
                message = "{validation.preferred-language.invalid}"
        )
        String language
) {
}
