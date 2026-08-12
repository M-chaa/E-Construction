package com.econstruction.dto.technical;

import com.econstruction.constants.ValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TechnicalCommentRequest(
        @NotBlank(message = "{validation.comment.required}")
        @Size(max = ValidationConstants.PROJECT_DESCRIPTION_MAX_LENGTH, message = "{validation.comment.max-size}")
        String comment
) {
}
