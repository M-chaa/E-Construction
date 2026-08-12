package com.econstruction.dto.report;

import java.util.List;

public record BilingualReportResponse(
        Long applicationId,
        boolean generated,
        List<ReportResponse> reports
) {
}
