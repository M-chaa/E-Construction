package com.econstruction.dto.secretary;

import com.econstruction.constants.ValidationConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectApplicationRequest(
        @NotBlank(message = "{validation.rejection-reason.required}")
        @Size(max = ValidationConstants.REJECTION_REASON_MAX_LENGTH, message = "{validation.rejection-reason.required}")
        String reason
) {
}
