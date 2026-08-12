package com.econstruction.controller;

import com.econstruction.constants.ApiPaths;
import com.econstruction.constants.FileConstants;
import com.econstruction.constants.MessageKeys;
import com.econstruction.constants.ValidationConstants;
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
import com.econstruction.exception.BadRequestException;
import com.econstruction.service.ApplicationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService applicationService;
    private final ObjectMapper objectMapper;

    @PostMapping(ApiPaths.API_APPLICATIONS)
    public ResponseEntity<BuildingPermitApplicationResponse> create(@Valid @RequestBody BuildingPermitApplicationRequest request) {
        return ResponseEntity.ok(applicationService.create(request));
    }

    @PostMapping(value = ApiPaths.API_APPLICATIONS_WITH_DOCUMENTS, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<BuildingPermitApplicationResponse> createWithDocuments(
            @RequestPart(ApiPaths.PART_APPLICATION) MultipartFile application,
            @RequestPart(ApiPaths.PART_FILES) List<MultipartFile> files,
            @RequestParam(ApiPaths.PARAM_DOCUMENT_TYPES) List<DocumentType> documentTypes
    ) {
        BuildingPermitApplicationRequest request = readApplication(application);
        return ResponseEntity.ok(applicationService.createWithDocuments(request, files, documentTypes));
    }

    @GetMapping(ApiPaths.API_APPLICATIONS)
    public ResponseEntity<Page<BuildingPermitApplicationResponse>> listMyApplications(@PageableDefault(size = ValidationConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
        return ResponseEntity.ok(applicationService.listMyApplications(pageable));
    }

    @GetMapping(ApiPaths.API_APPLICATIONS_MY_APPLICATIONS)
    public ResponseEntity<Page<BuildingPermitApplicationResponse>> listMyApplicationsConnected(@PageableDefault(size = ValidationConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
        return ResponseEntity.ok(applicationService.listMyApplications(pageable));
    }

    @GetMapping(ApiPaths.API_APPLICATION_BY_ID)
    public ResponseEntity<BuildingPermitApplicationResponse> getMyApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getMyApplication(id));
    }

    @PutMapping(ApiPaths.API_APPLICATION_BY_ID)
    public ResponseEntity<BuildingPermitApplicationResponse> update(@PathVariable Long id, @Valid @RequestBody BuildingPermitApplicationRequest request) {
        return ResponseEntity.ok(applicationService.update(id, request));
    }

    @DeleteMapping(ApiPaths.API_APPLICATION_BY_ID)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        applicationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping({ApiPaths.API_APPLICATION_REPORT, ApiPaths.API_APPLICATION_REPORT_DOWNLOAD})
    public ResponseEntity<Resource> downloadMyReport(
            @PathVariable Long id,
            @RequestParam(name = ApiPaths.PARAM_LANGUAGE, defaultValue = "fr") String language
    ) {
        Resource resource = applicationService.downloadMyReport(id, language);
        return pdf(resource);
    }

    @GetMapping(ApiPaths.API_APPLICATIONS_TECHNICAL_AGENTS)
    public ResponseEntity<Page<BuildingPermitApplicationResponse>> listSubmittedApplications(@PageableDefault(size = ValidationConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
        return ResponseEntity.ok(applicationService.listSubmittedApplications(pageable));
    }

    @PutMapping(ApiPaths.API_APPLICATIONS_TECHNICAL_AGENT_VALIDATE)
    public ResponseEntity<BuildingPermitApplicationResponse> technicallyValidate(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.technicallyValidate(id));
    }

    @GetMapping(ApiPaths.API_APPLICATIONS_SECRETARIES)
    public ResponseEntity<Page<BuildingPermitApplicationResponse>> listTechnicallyValidatedApplications(@PageableDefault(size = ValidationConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
        return ResponseEntity.ok(applicationService.listTechnicallyValidatedApplications(pageable));
    }

    @PutMapping(ApiPaths.API_APPLICATIONS_SECRETARY_APPROVE)
    public ResponseEntity<BuildingPermitApplicationResponse> approveFromApplicationsPath(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.approve(id));
    }

    @PostMapping(ApiPaths.API_APPLICATIONS_SECRETARY_GENERATE_REPORT)
    public ResponseEntity<BilingualReportResponse> generateReportFromApplicationsPath(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.generateReport(id));
    }

    @GetMapping(ApiPaths.API_TECHNICAL_AGENT_APPLICATIONS)
    public ResponseEntity<Page<BuildingPermitApplicationResponse>> listTechnicalApplications(
            @RequestParam(required = false) ApplicationStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate submissionDate,
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) String citizen,
            @PageableDefault(size = ValidationConstants.DEFAULT_PAGE_SIZE) Pageable pageable
    ) {
        return ResponseEntity.ok(applicationService.listTechnicalApplications(status, submissionDate, reference, citizen, pageable));
    }

    @GetMapping(ApiPaths.API_TECHNICAL_AGENT_APPLICATION_BY_ID)
    public ResponseEntity<TechnicalAgentApplicationDetailsResponse> getTechnicalApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getTechnicalApplication(id));
    }

    @GetMapping(ApiPaths.API_TECHNICAL_AGENT_DOCUMENT_DOWNLOAD)
    public ResponseEntity<Resource> downloadTechnicalDocument(@PathVariable Long id) {
        Resource resource = applicationService.downloadTechnicalDocument(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, attachmentHeader(resource))
                .body(resource);
    }

    @PostMapping(ApiPaths.API_TECHNICAL_AGENT_APPLICATION_COMMENTS)
    public ResponseEntity<TechnicalCommentResponse> addTechnicalComment(
            @PathVariable Long id,
            @Valid @RequestBody TechnicalCommentRequest request
    ) {
        return ResponseEntity.ok(applicationService.addTechnicalComment(id, request));
    }

    @PostMapping(ApiPaths.API_TECHNICAL_AGENT_REQUEST_ADDITIONAL_DOCUMENTS)
    public ResponseEntity<BuildingPermitApplicationResponse> requestAdditionalDocuments(
            @PathVariable Long id,
            @Valid @RequestBody AdditionalDocumentsRequest request
    ) {
        return ResponseEntity.ok(applicationService.requestAdditionalDocuments(id, request));
    }

    @PostMapping(ApiPaths.API_TECHNICAL_AGENT_VALIDATE_DOCUMENTS)
    public ResponseEntity<BuildingPermitApplicationResponse> validateDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.validateDocuments(id));
    }

    @GetMapping(ApiPaths.API_TECHNICAL_AGENT_APPLICATION_HISTORY)
    public ResponseEntity<List<ApplicationHistoryResponse>> getTechnicalHistory(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getTechnicalHistory(id));
    }

    @GetMapping(ApiPaths.API_SECRETARY_APPLICATIONS)
    public ResponseEntity<Page<BuildingPermitApplicationResponse>> listSecretaryApplications(@PageableDefault(size = ValidationConstants.DEFAULT_PAGE_SIZE) Pageable pageable) {
        return ResponseEntity.ok(applicationService.listReadyApplications(pageable));
    }

    @GetMapping(ApiPaths.API_SECRETARY_APPLICATION_BY_ID)
    public ResponseEntity<SecretaryApplicationDetailsResponse> getSecretaryApplication(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getSecretaryApplication(id));
    }

    @PostMapping(ApiPaths.API_SECRETARY_APPROVE)
    public ResponseEntity<BuildingPermitApplicationResponse> approve(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.approve(id));
    }

    @PostMapping(ApiPaths.API_SECRETARY_REJECT)
    public ResponseEntity<BuildingPermitApplicationResponse> reject(
            @PathVariable Long id,
            @Valid @RequestBody RejectApplicationRequest request
    ) {
        return ResponseEntity.ok(applicationService.reject(id, request));
    }

    @PostMapping(ApiPaths.API_SECRETARY_GENERATE_REPORT)
    public ResponseEntity<BilingualReportResponse> generateReport(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.generateReport(id));
    }

    @GetMapping(ApiPaths.API_SECRETARY_REPORT_DOWNLOAD)
    public ResponseEntity<Resource> downloadSecretaryReport(
            @PathVariable Long id,
            @RequestParam(name = ApiPaths.PARAM_LANGUAGE, defaultValue = "fr") String language
    ) {
        Resource resource = applicationService.downloadSecretaryReport(id, language);
        return pdf(resource);
    }

    @GetMapping(ApiPaths.API_SECRETARY_APPLICATION_HISTORY)
    public ResponseEntity<List<ApplicationHistoryResponse>> getSecretaryHistory(@PathVariable Long id) {
        return ResponseEntity.ok(applicationService.getSecretaryHistory(id));
    }

    private BuildingPermitApplicationRequest readApplication(MultipartFile application) {
        try {
            return objectMapper.readValue(application.getInputStream(), BuildingPermitApplicationRequest.class);
        } catch (IOException ex) {
            throw new BadRequestException(MessageKeys.APPLICATION_INVALID_JSON);
        }
    }

    private ResponseEntity<Resource> pdf(Resource resource) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, attachmentHeader(resource))
                .body(resource);
    }

    private String attachmentHeader(Resource resource) {
        return FileConstants.ATTACHMENT_HEADER_PREFIX + resource.getFilename() + FileConstants.ATTACHMENT_HEADER_SUFFIX;
    }
}
