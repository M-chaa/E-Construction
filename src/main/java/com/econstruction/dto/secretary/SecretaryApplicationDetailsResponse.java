package com.econstruction.dto.secretary;

import com.econstruction.dto.application.BuildingPermitApplicationResponse;
import com.econstruction.dto.technical.ApplicationHistoryResponse;
import com.econstruction.dto.technical.TechnicalCommentResponse;

import java.util.List;

public record SecretaryApplicationDetailsResponse(
        BuildingPermitApplicationResponse application,
        List<TechnicalCommentResponse> technicalComments,
        List<ApplicationHistoryResponse> history
) {
}
