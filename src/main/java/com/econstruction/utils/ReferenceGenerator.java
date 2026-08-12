package com.econstruction.utils;

import com.econstruction.constants.ReferenceConstants;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
public class ReferenceGenerator {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(ReferenceConstants.DATE_TIME_PATTERN);

    public String referenceDemande() {
        return ReferenceConstants.APPLICATION_PREFIX + LocalDateTime.now().format(FORMATTER) + ReferenceConstants.SEPARATOR + identifiantCourt();
    }

    public String referenceReport() {
        return ReferenceConstants.REPORT_PREFIX + LocalDateTime.now().format(FORMATTER) + ReferenceConstants.SEPARATOR + identifiantCourt();
    }

    private String identifiantCourt() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
