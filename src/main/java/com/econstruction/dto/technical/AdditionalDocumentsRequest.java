package com.econstruction.dto.technical;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record AdditionalDocumentsRequest(
        List<String> documents,
        @NotBlank(message = "{validation.rejection-reason.required}") String reason,
        String comment
) {
}
