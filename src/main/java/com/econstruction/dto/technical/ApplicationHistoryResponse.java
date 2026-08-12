package com.econstruction.dto.technical;

import com.econstruction.enums.ApplicationStatus;

import java.time.LocalDateTime;

public record ApplicationHistoryResponse(
        Long id,
        Long applicationId,
        ApplicationStatus previousStatus,
        ApplicationStatus newStatus,
        String action,
        String comment,
        LocalDateTime createdAt
) {
}
