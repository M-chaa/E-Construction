package com.econstruction.service.impl;

import com.econstruction.constants.MailConstants;
import com.econstruction.constants.Messages;
import com.econstruction.constants.MessageKeys;
import com.econstruction.constants.ReportConstants;
import com.econstruction.dto.application.BuildingPermitApplicationRequest;
import com.econstruction.dto.application.BuildingPermitApplicationResponse;
import com.econstruction.dto.document.DocumentRequest;
import com.econstruction.dto.report.BilingualReportResponse;
import com.econstruction.dto.secretary.RejectApplicationRequest;
import com.econstruction.dto.secretary.SecretaryApplicationDetailsResponse;
import com.econstruction.dto.technical.AdditionalDocumentsRequest;
import com.econstruction.dto.technical.ApplicationHistoryResponse;
import com.econstruction.dto.technical.TechnicalAgentApplicationDetailsResponse;
import com.econstruction.dto.technical.TechnicalCommentRequest;
import com.econstruction.dto.technical.TechnicalCommentResponse;
import com.econstruction.entity.ApplicationHistory;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.Document;
import com.econstruction.entity.Notification;
import com.econstruction.entity.TechnicalComment;
import com.econstruction.entity.User;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.DocumentType;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.BadRequestException;
import com.econstruction.exception.ResourceNotFoundException;
import com.econstruction.mapper.BuildingPermitApplicationMapper;
import com.econstruction.repository.ApplicationHistoryRepository;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.DocumentRepository;
import com.econstruction.repository.NotificationRepository;
import com.econstruction.repository.TechnicalCommentRepository;
import com.econstruction.service.ApplicationService;
import com.econstruction.service.DocumentService;
import com.econstruction.service.EmailService;
import com.econstruction.service.ReportDownloadService;
import com.econstruction.service.ReportGenerationService;
import com.econstruction.utils.CurrentUserProvider;
import com.econstruction.utils.ReferenceGenerator;
import jakarta.persistence.criteria.JoinType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationServiceImpl implements ApplicationService {

    private final BuildingPermitApplicationRepository applicationRepository;
    private final DocumentRepository documentRepository;
    private final ApplicationHistoryRepository historyRepository;
    private final TechnicalCommentRepository technicalCommentRepository;
    private final NotificationRepository notificationRepository;
    private final BuildingPermitApplicationMapper applicationMapper;
    private final CurrentUserProvider currentUserProvider;
    private final ReferenceGenerator referenceGenerator;
    private final DocumentService documentService;
    private final EmailService emailService;
    private final ReportGenerationService reportGenerationService;
    private final ReportDownloadService reportDownloadService;

    @Override
    @Transactional
    public BuildingPermitApplicationResponse create(BuildingPermitApplicationRequest request) {
        validateApplication(request);
        Citizen citizen = connectedCitizen();
        BuildingPermitApplication application = applicationMapper.toEntity(request);
        application.setCitizen(citizen);
        application.setReference(referenceGenerator.referenceDemande());
        application.setCreatedAt(LocalDateTime.now());
        application.setUpdatedAt(LocalDateTime.now());
        application.setStatus(ApplicationStatus.DRAFT);
        if (application.getDocuments() == null) {
            application.setDocuments(new ArrayList<>());
        }
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse createWithDocuments(
            BuildingPermitApplicationRequest request,
            List<MultipartFile> files,
            List<DocumentType> documentTypes
    ) {
        if (files == null || files.isEmpty()) {
            throw new BadRequestException(MessageKeys.DOCUMENT_REQUIRED);
        }
        if (documentTypes == null || documentTypes.size() != files.size()) {
            throw new BadRequestException(MessageKeys.DOCUMENT_FILE_DOCUMENT_TYPE_REQUIRED);
        }
        if (documentTypes.stream().anyMatch(Objects::isNull)) {
            throw new BadRequestException(MessageKeys.DOCUMENT_TYPE_REQUIRED);
        }
        if (files.stream().anyMatch(file -> file == null || file.isEmpty())) {
            throw new BadRequestException(MessageKeys.DOCUMENT_FILE_REQUIRED_FOR_EACH);
        }

        BuildingPermitApplicationResponse application = create(request);
        for (int index = 0; index < files.size(); index++) {
            documentService.upload(application.id(), new DocumentRequest(documentTypes.get(index), null), files.get(index));
        }
        return getMyApplication(application.id());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuildingPermitApplicationResponse> listMyApplications(Pageable pageable) {
        log.info("MY_APPLICATIONS_DESC_SORT_VERSION_ACTIVE");
        return applicationRepository.findByCitizenOrderByCreatedAtDescIdDesc(connectedCitizen(), pageable)
                .map(applicationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BuildingPermitApplicationResponse getMyApplication(Long id) {
        return applicationMapper.toResponse(findApplicationForCitizen(id));
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse update(Long id, BuildingPermitApplicationRequest request) {
        BuildingPermitApplication application = findApplicationForCitizen(id);
        if (application.getStatus() != ApplicationStatus.DRAFT && application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new BadRequestException(MessageKeys.APPLICATION_ONLY_DRAFT_OR_SUBMITTED_CAN_BE_UPDATED);
        }
        applicationMapper.updateEntity(request, application);
        application.setUpdatedAt(LocalDateTime.now());
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        BuildingPermitApplication application = findApplicationForCitizen(id);
        if (application.getStatus() != ApplicationStatus.DRAFT) {
            throw new BadRequestException(MessageKeys.APPLICATION_ONLY_DRAFT_CAN_BE_DELETED);
        }
        applicationRepository.delete(application);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadMyReport(Long id, String languageCode) {
        return reportDownloadService.downloadMyReport(id, reportLanguage(languageCode));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuildingPermitApplicationResponse> listSubmittedApplications(Pageable pageable) {
        return applicationRepository.findByStatus(ApplicationStatus.SUBMITTED, pageable)
                .map(applicationMapper::toResponse);
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse technicallyValidate(Long id) {
        BuildingPermitApplication application = findApplication(id);
        if (application.getStatus() != ApplicationStatus.SUBMITTED) {
            throw new BadRequestException(MessageKeys.APPLICATION_ONLY_SUBMITTED_CAN_BE_TECHNICALLY_VALIDATED);
        }
        if (application.getDocuments().isEmpty()) {
            throw new BadRequestException(MessageKeys.APPLICATION_DOCUMENTS_REQUIRED_BEFORE_VALIDATION);
        }

        application.getDocuments().forEach(document -> {
            document.setValid(true);
            document.setComment(validationComment(document));
        });
        application.setStatus(ApplicationStatus.TECHNICALLY_VALIDATED);
        application.setUpdatedAt(LocalDateTime.now());
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuildingPermitApplicationResponse> listTechnicallyValidatedApplications(Pageable pageable) {
        return applicationRepository.findByStatusIn(List.of(ApplicationStatus.VALIDATED, ApplicationStatus.TECHNICALLY_VALIDATED), pageable)
                .map(applicationMapper::toResponse);
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse approve(Long id) {
        BuildingPermitApplication application = findApplication(id);
        if (application.getStatus() != ApplicationStatus.VALIDATED && application.getStatus() != ApplicationStatus.TECHNICALLY_VALIDATED) {
            throw new BadRequestException(MessageKeys.APPLICATION_CANNOT_BE_APPROVED);
        }
        ApplicationStatus previousStatus = application.getStatus();
        application.setStatus(ApplicationStatus.APPROVED);
        application.setUpdatedAt(LocalDateTime.now());
        saveHistory(application, previousStatus, ApplicationStatus.APPROVED, ReportConstants.ACTION_APPLICATION_APPROVED, Messages.APPLICATION_APPROVED_COMMENT);
        notifyCitizen(application, Messages.APPLICATION_APPROVED_TITLE, Messages.CITIZEN_APPLICATION_APPROVED_PREFIX + application.getReference() + Messages.CITIZEN_APPLICATION_APPROVED_SUFFIX);
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public BilingualReportResponse generateReport(Long id) {
        return reportGenerationService.generateBuildingPermitReport(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuildingPermitApplicationResponse> listTechnicalApplications(
            ApplicationStatus status,
            LocalDate submissionDate,
            String reference,
            String citizen,
            Pageable pageable
    ) {
        return applicationRepository.findAll(filters(status, submissionDate, reference, citizen), pageable)
                .map(applicationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public TechnicalAgentApplicationDetailsResponse getTechnicalApplication(Long id) {
        BuildingPermitApplication application = findApplication(id);
        return new TechnicalAgentApplicationDetailsResponse(
                applicationMapper.toResponse(application),
                mapHistory(historyRepository.findByApplicationOrderByCreatedAtAsc(application)),
                mapComments(technicalCommentRepository.findByApplicationOrderByCreatedAtAsc(application))
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadTechnicalDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.DOCUMENT_NOT_FOUND));
        try {
            Resource resource = new UrlResource(Path.of(document.getFilePath()).toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException(MessageKeys.DOCUMENT_FILE_NOT_FOUND);
            }
            return resource;
        } catch (IOException ex) {
            throw new ResourceNotFoundException(MessageKeys.DOCUMENT_FILE_NOT_FOUND);
        }
    }

    @Override
    @Transactional
    public TechnicalCommentResponse addTechnicalComment(Long applicationId, TechnicalCommentRequest request) {
        BuildingPermitApplication application = findApplication(applicationId);
        ensureNotClosedForTechnicalAgent(application);
        TechnicalComment comment = saveComment(application, request.comment(), null, null);
        saveHistory(application, application.getStatus(), application.getStatus(), ReportConstants.ACTION_COMMENT_ADDED, request.comment());
        return mapComment(comment);
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse requestAdditionalDocuments(Long applicationId, AdditionalDocumentsRequest request) {
        BuildingPermitApplication application = findApplication(applicationId);
        ensureNotClosedForTechnicalAgent(application);
        if (!canRequestAdditionalDocuments(application.getStatus())) {
            throw new BadRequestException(MessageKeys.APPLICATION_ADDITIONAL_DOCUMENTS_ONLY_FOR_ACTIVE);
        }
        if (request.documents() == null || request.documents().isEmpty()) {
            throw new BadRequestException(MessageKeys.APPLICATION_REQUESTED_DOCUMENTS_REQUIRED);
        }

        ApplicationStatus previousStatus = application.getStatus();
        application.setStatus(ApplicationStatus.INCOMPLETE);
        application.setUpdatedAt(LocalDateTime.now());
        saveComment(application, defaultComment(request.comment()), request.reason(), String.join(", ", request.documents()));
        saveHistory(application, previousStatus, ApplicationStatus.INCOMPLETE, ReportConstants.ACTION_ADDITIONAL_DOCUMENTS_REQUESTED, request.reason());
        notifyCitizen(application, Messages.ADDITIONAL_DOCUMENTS_REQUESTED,
                Messages.CITIZEN_ADDITIONAL_DOCUMENTS_PREFIX + application.getReference());
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse validateDocuments(Long applicationId) {
        BuildingPermitApplication application = findApplication(applicationId);
        ensureNotClosedForTechnicalAgent(application);
        if (application.getDocuments() == null || application.getDocuments().isEmpty()) {
            throw new BadRequestException(MessageKeys.APPLICATION_CANNOT_VALIDATE_WITHOUT_DOCUMENTS);
        }

        ApplicationStatus previousStatus = application.getStatus();
        application.getDocuments().forEach(document -> document.setValid(true));
        application.setStatus(ApplicationStatus.VALIDATED);
        application.setUpdatedAt(LocalDateTime.now());
        saveHistory(application, previousStatus, ApplicationStatus.VALIDATED, ReportConstants.ACTION_DOCUMENTS_VALIDATED, Messages.DOCUMENTS_VALIDATED_COMMENT);
        notifyCitizen(application, Messages.DOCUMENTS_VALIDATED,
                Messages.CITIZEN_DOCUMENTS_VALIDATED_PREFIX + application.getReference() + Messages.CITIZEN_DOCUMENTS_VALIDATED_SUFFIX);
        return applicationMapper.toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationHistoryResponse> getTechnicalHistory(Long applicationId) {
        BuildingPermitApplication application = findApplication(applicationId);
        return mapHistory(historyRepository.findByApplicationOrderByCreatedAtAsc(application));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BuildingPermitApplicationResponse> listReadyApplications(Pageable pageable) {
        return applicationRepository.findByStatus(ApplicationStatus.VALIDATED, pageable)
                .map(applicationMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SecretaryApplicationDetailsResponse getSecretaryApplication(Long id) {
        BuildingPermitApplication application = findApplication(id);
        return new SecretaryApplicationDetailsResponse(
                applicationMapper.toResponse(application),
                mapComments(technicalCommentRepository.findByApplicationOrderByCreatedAtAsc(application)),
                mapHistory(historyRepository.findByApplicationOrderByCreatedAtAsc(application))
        );
    }

    @Override
    @Transactional
    public BuildingPermitApplicationResponse reject(Long id, RejectApplicationRequest request) {
        BuildingPermitApplication application = findApplication(id);
        ensureNotClosedForSecretary(application);
        ApplicationStatus previousStatus = application.getStatus();
        application.setStatus(ApplicationStatus.REJECTED);
        application.setUpdatedAt(LocalDateTime.now());
        saveHistory(application, previousStatus, ApplicationStatus.REJECTED, ReportConstants.ACTION_APPLICATION_REJECTED, request.reason());
        notifyCitizen(application, Messages.APPLICATION_REJECTED_TITLE,
                Messages.CITIZEN_APPLICATION_APPROVED_PREFIX + application.getReference() + Messages.CITIZEN_APPLICATION_REJECTED_SUFFIX + request.reason());
        BuildingPermitApplication saved = applicationRepository.save(application);
        try {
            emailService.sendRejectedApplicationEmail(saved, request.reason());
        } catch (RuntimeException ex) {
            log.warn(MailConstants.LOG_REJECTION_EMAIL_FAILED, application.getId(), ex);
        }
        return applicationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Resource downloadSecretaryReport(Long id, String languageCode) {
        return reportDownloadService.downloadReport(id, reportLanguage(languageCode));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ApplicationHistoryResponse> getSecretaryHistory(Long id) {
        BuildingPermitApplication application = findApplication(id);
        return mapHistory(historyRepository.findByApplicationOrderByCreatedAtAsc(application));
    }

    private Specification<BuildingPermitApplication> filters(
            ApplicationStatus status,
            LocalDate submissionDate,
            String reference,
            String citizen
    ) {
        return (root, query, criteriaBuilder) -> {
            if (!Long.class.equals(query.getResultType()) && !long.class.equals(query.getResultType())) {
                root.fetch("citizen", JoinType.LEFT);
                root.fetch("documents", JoinType.LEFT);
                root.fetch("reports", JoinType.LEFT);
                query.distinct(true);
            }

            var predicate = criteriaBuilder.conjunction();
            if (status != null) {
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.equal(root.get("status"), status));
            }
            if (submissionDate != null) {
                LocalDateTime start = submissionDate.atStartOfDay();
                LocalDateTime end = submissionDate.plusDays(1).atStartOfDay();
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.between(root.get("createdAt"), start, end));
            }
            if (reference != null && !reference.isBlank()) {
                predicate = criteriaBuilder.and(predicate,
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("reference")), "%" + reference.toLowerCase() + "%"));
            }
            if (citizen != null && !citizen.isBlank()) {
                var citizenJoin = root.join("citizen", JoinType.LEFT);
                String pattern = "%" + citizen.toLowerCase() + "%";
                predicate = criteriaBuilder.and(predicate, criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(citizenJoin.get("firstName")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(citizenJoin.get("lastName")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(citizenJoin.get("email")), pattern)
                ));
            }
            return predicate;
        };
    }

    private BuildingPermitApplication findApplicationForCitizen(Long id) {
        Citizen citizen = connectedCitizen();
        BuildingPermitApplication application = findApplication(id);
        if (!Objects.equals(application.getCitizen().getId(), citizen.getId())) {
            throw new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND);
        }
        return application;
    }

    private BuildingPermitApplication findApplication(Long id) {
        return applicationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND));
    }

    private Citizen connectedCitizen() {
        User user = currentUserProvider.currentUser();
        if (user instanceof Citizen citizen) {
            return citizen;
        }
        throw new BadRequestException(MessageKeys.USER_NOT_CITIZEN);
    }

    private PreferredLanguage reportLanguage(String languageCode) {
        try {
            return PreferredLanguage.fromCode(languageCode);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(MessageKeys.PREFERRED_LANGUAGE_INVALID);
        }
    }

    private void validateApplication(BuildingPermitApplicationRequest request) {
        if (request == null) {
            throw new BadRequestException(MessageKeys.APPLICATION_REQUIRED);
        }
        if (request.projectDescription() == null || request.projectDescription().isBlank()) {
            throw new BadRequestException(MessageKeys.VALIDATION_PROJECT_DESCRIPTION_REQUIRED);
        }
        if (request.landAddress() == null || request.landAddress().isBlank()) {
            throw new BadRequestException(MessageKeys.VALIDATION_LAND_ADDRESS_REQUIRED);
        }
        if (request.landArea() == null || request.landArea().compareTo(BigDecimal.ONE) < 0) {
            throw new BadRequestException(MessageKeys.VALIDATION_LAND_AREA_MINIMUM);
        }
        if (request.workType() == null || request.workType().isBlank()) {
            throw new BadRequestException(MessageKeys.VALIDATION_WORK_TYPE_REQUIRED);
        }
    }

    private void ensureNotClosedForTechnicalAgent(BuildingPermitApplication application) {
        if (application.getStatus() == ApplicationStatus.APPROVED || application.getStatus() == ApplicationStatus.COMPLETED) {
            throw new BadRequestException(MessageKeys.APPLICATION_ALREADY_PROCESSED);
        }
    }

    private void ensureNotClosedForSecretary(BuildingPermitApplication application) {
        if (application.getStatus() == ApplicationStatus.REJECTED || application.getStatus() == ApplicationStatus.COMPLETED) {
            throw new BadRequestException(MessageKeys.APPLICATION_ALREADY_PROCESSED);
        }
    }

    private boolean canRequestAdditionalDocuments(ApplicationStatus status) {
        return status == ApplicationStatus.DRAFT
                || status == ApplicationStatus.SUBMITTED
                || status == ApplicationStatus.INCOMPLETE;
    }

    private TechnicalComment saveComment(
            BuildingPermitApplication application,
            String commentText,
            String reason,
            String requestedDocuments
    ) {
        User author = currentUserProvider.currentUser();
        TechnicalComment comment = new TechnicalComment();
        comment.setApplication(application);
        comment.setAuthor(author);
        comment.setComment(commentText);
        comment.setReason(reason);
        comment.setRequestedDocuments(requestedDocuments);
        comment.setCreatedAt(LocalDateTime.now());
        return technicalCommentRepository.save(comment);
    }

    private void saveHistory(
            BuildingPermitApplication application,
            ApplicationStatus previousStatus,
            ApplicationStatus newStatus,
            String action,
            String comment
    ) {
        ApplicationHistory history = new ApplicationHistory();
        history.setApplication(application);
        history.setPreviousStatus(previousStatus);
        history.setNewStatus(newStatus);
        history.setAction(action);
        history.setComment(comment);
        history.setCreatedAt(LocalDateTime.now());
        historyRepository.save(history);
    }

    private void notifyCitizen(BuildingPermitApplication application, String title, String message) {
        Notification notification = new Notification();
        notification.setRecipient(application.getCitizen());
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        notificationRepository.save(notification);
    }

    private String defaultComment(String comment) {
        return comment == null || comment.isBlank()
                ? Messages.ADDITIONAL_DOCUMENTS_REQUESTED
                : comment;
    }

    private String validationComment(Document document) {
        return document.getComment() == null || document.getComment().isBlank()
                ? Messages.DOCUMENT_VALIDATED_BY_TECHNICAL_SERVICE
                : document.getComment();
    }

    private List<ApplicationHistoryResponse> mapHistory(List<ApplicationHistory> history) {
        return history.stream()
                .map(item -> new ApplicationHistoryResponse(
                        item.getId(),
                        item.getApplication().getId(),
                        item.getPreviousStatus(),
                        item.getNewStatus(),
                        item.getAction(),
                        item.getComment(),
                        item.getCreatedAt()
                ))
                .toList();
    }

    private List<TechnicalCommentResponse> mapComments(List<TechnicalComment> comments) {
        return comments.stream().map(this::mapComment).toList();
    }

    private TechnicalCommentResponse mapComment(TechnicalComment comment) {
        User author = comment.getAuthor();
        return new TechnicalCommentResponse(
                comment.getId(),
                comment.getApplication().getId(),
                author.getId(),
                author.getFirstName() + " " + author.getLastName(),
                comment.getComment(),
                comment.getReason(),
                comment.getRequestedDocuments(),
                comment.getCreatedAt()
        );
    }
}
