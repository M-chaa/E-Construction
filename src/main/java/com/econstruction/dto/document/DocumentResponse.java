package com.econstruction.dto.document;

import com.econstruction.enums.DocumentType;

import java.time.LocalDateTime;

public record DocumentResponse(
        Long id,
        String fileName,
        DocumentType type,
        String filePath,
        String contentType,
        LocalDateTime uploadedAt,
        Long fileSize,
        boolean valid,
        String comment
) {
}
