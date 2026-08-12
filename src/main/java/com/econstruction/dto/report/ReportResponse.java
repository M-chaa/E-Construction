package com.econstruction.dto.report;

import com.econstruction.enums.PreferredLanguage;

import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        String reference,
        String fileName,
        String filePath,
        LocalDateTime generatedAt,
        String pdfPath,
        PreferredLanguage language,
        String languageCode
) {
}
