package com.econstruction.dto.application;

import com.econstruction.dto.document.DocumentResponse;
import com.econstruction.dto.report.ReportResponse;
import com.econstruction.enums.ApplicationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BuildingPermitApplicationResponse(
        Long id,
        String reference,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        ApplicationStatus status,
        String projectDescription,
        String landAddress,
        BigDecimal landArea,
        String workType,
        Long citizenId,
        String fullNameCitizen,
        List<DocumentResponse> documents,
        ReportResponse report,
        List<ReportResponse> reports
) {
}
