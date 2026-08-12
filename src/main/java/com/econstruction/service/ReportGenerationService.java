package com.econstruction.service;

import com.econstruction.dto.report.BilingualReportResponse;

public interface ReportGenerationService {

    BilingualReportResponse generateBuildingPermitReport(Long applicationId);
}
