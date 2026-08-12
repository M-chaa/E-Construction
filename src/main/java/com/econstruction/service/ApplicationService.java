package com.econstruction.service;

import com.econstruction.dto.application.BuildingPermitApplicationRequest;
import com.econstruction.dto.application.BuildingPermitApplicationResponse;
import com.econstruction.dto.report.BilingualReportResponse;
import com.econstruction.dto.secretary.RejectApplicationRequest;
import com.econstruction.dto.secretary.SecretaryApplicationDetailsResponse;
import com.econstruction.dto.technical.AdditionalDocumentsRequest;
import com.econstruction.dto.technical.ApplicationHistoryResponse;
import com.econstruction.dto.technical.TechnicalAgentApplicationDetailsResponse;
import com.econstruction.dto.technical.TechnicalCommentRequest;
import com.econstruction.dto.technical.TechnicalCommentResponse;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.DocumentType;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

public interface ApplicationService {

    // Citizen operations

    BuildingPermitApplicationResponse create(BuildingPermitApplicationRequest request);

    BuildingPermitApplicationResponse createWithDocuments(
            BuildingPermitApplicationRequest request,
            List<MultipartFile> files,
            List<DocumentType> documentTypes
    );

    Page<BuildingPermitApplicationResponse> listMyApplications(Pageable pageable);

    BuildingPermitApplicationResponse getMyApplication(Long id);

    BuildingPermitApplicationResponse update(Long id, BuildingPermitApplicationRequest request);

    void delete(Long id);

    Resource downloadMyReport(Long id, String languageCode);

    // Legacy application-scoped technical and secretary operations

    Page<BuildingPermitApplicationResponse> listSubmittedApplications(Pageable pageable);

    BuildingPermitApplicationResponse technicallyValidate(Long id);

    Page<BuildingPermitApplicationResponse> listTechnicallyValidatedApplications(Pageable pageable);

    BuildingPermitApplicationResponse approve(Long id);

    BilingualReportResponse generateReport(Long id);

    // Technical Agent operations

    Page<BuildingPermitApplicationResponse> listTechnicalApplications(
            ApplicationStatus status,
            LocalDate submissionDate,
            String reference,
            String citizen,
            Pageable pageable
    );

    TechnicalAgentApplicationDetailsResponse getTechnicalApplication(Long id);

    Resource downloadTechnicalDocument(Long documentId);

    TechnicalCommentResponse addTechnicalComment(Long applicationId, TechnicalCommentRequest request);

    BuildingPermitApplicationResponse requestAdditionalDocuments(Long applicationId, AdditionalDocumentsRequest request);

    BuildingPermitApplicationResponse validateDocuments(Long applicationId);

    List<ApplicationHistoryResponse> getTechnicalHistory(Long applicationId);

    // Secretary operations

    Page<BuildingPermitApplicationResponse> listReadyApplications(Pageable pageable);

    SecretaryApplicationDetailsResponse getSecretaryApplication(Long id);

    BuildingPermitApplicationResponse reject(Long id, RejectApplicationRequest request);

    Resource downloadSecretaryReport(Long id, String languageCode);

    List<ApplicationHistoryResponse> getSecretaryHistory(Long id);
}
