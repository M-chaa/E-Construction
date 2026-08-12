package com.econstruction.dto.technical;

import com.econstruction.dto.application.BuildingPermitApplicationResponse;

import java.util.List;

public record TechnicalAgentApplicationDetailsResponse(
        BuildingPermitApplicationResponse application,
        List<ApplicationHistoryResponse> history,
        List<TechnicalCommentResponse> comments
) {
}
