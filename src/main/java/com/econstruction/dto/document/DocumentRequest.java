package com.econstruction.dto.document;

import com.econstruction.enums.DocumentType;
import jakarta.validation.constraints.NotNull;

public record DocumentRequest(
        @NotNull(message = "{validation.document-type.required}") DocumentType type,
        String comment
) {
}
