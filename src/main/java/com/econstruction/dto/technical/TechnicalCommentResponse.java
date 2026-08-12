package com.econstruction.dto.technical;

import java.time.LocalDateTime;

public record TechnicalCommentResponse(
        Long id,
        Long applicationId,
        Long authorId,
        String authorName,
        String comment,
        String reason,
        String requestedDocuments,
        LocalDateTime createdAt
) {
}
