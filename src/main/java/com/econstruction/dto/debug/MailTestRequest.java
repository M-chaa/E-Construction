package com.econstruction.dto.debug;

import jakarta.validation.constraints.NotBlank;

public record MailTestRequest(
        @NotBlank(message = "{validation.recipient.required}") String to
) {
}
