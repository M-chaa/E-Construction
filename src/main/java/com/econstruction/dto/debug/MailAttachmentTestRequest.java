package com.econstruction.dto.debug;

import jakarta.validation.constraints.NotBlank;

public record MailAttachmentTestRequest(
        @NotBlank(message = "{validation.recipient.required}") String to,
        @NotBlank(message = "{validation.file-path.required}") String filePath
) {
}
