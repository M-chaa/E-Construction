package com.econstruction.service;

import com.econstruction.enums.PreferredLanguage;
import org.springframework.core.io.Resource;

public interface ReportDownloadService {

    Resource downloadMyReport(Long applicationId, PreferredLanguage language);

    Resource downloadReport(Long applicationId, PreferredLanguage language);
}
