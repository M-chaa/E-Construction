package com.econstruction.service.impl;

import com.econstruction.constants.AppProperties;
import com.econstruction.constants.FileConstants;
import com.econstruction.constants.Messages;
import com.econstruction.constants.MessageKeys;
import com.econstruction.constants.ReferenceConstants;
import com.econstruction.constants.ValidationConstants;
import com.econstruction.dto.document.DocumentRequest;
import com.econstruction.dto.document.DocumentResponse;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.BuildingPermitApplication;
import com.econstruction.entity.Document;
import com.econstruction.entity.User;
import com.econstruction.enums.ApplicationStatus;
import com.econstruction.enums.DocumentType;
import com.econstruction.exception.BadRequestException;
import com.econstruction.exception.ResourceNotFoundException;
import com.econstruction.mapper.DocumentMapper;
import com.econstruction.repository.BuildingPermitApplicationRepository;
import com.econstruction.repository.DocumentRepository;
import com.econstruction.service.DocumentService;
import com.econstruction.utils.CurrentUserProvider;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private static final Set<DocumentType> TYPES_REQUIS = EnumSet.of(
            DocumentType.SIGNED_APPLICATION,
            DocumentType.PROPERTY_CERTIFICATE,
            DocumentType.CONSTRUCTION_PROJECT,
            DocumentType.NATIONAL_ID_COPY
    );

    private final DocumentRepository documentRepository;
    private final BuildingPermitApplicationRepository buildingPermitApplicationRepository;
    private final DocumentMapper documentMapper;
    private final CurrentUserProvider currentUserProvider;

    @Value(AppProperties.STORAGE_DOCUMENTS_DIR)
    private Path documentsDir;

    @PostConstruct
    void initializeDocumentsDirectory() {
        try {
            Files.createDirectories(documentsDir);
        } catch (IOException ex) {
            throw new IllegalStateException(Messages.DOCUMENT_STORAGE_DIRECTORY_CREATION_FAILED, ex);
        }
    }

    @Override
    @Transactional
    public DocumentResponse upload(Long applicationId, DocumentRequest request, MultipartFile file) {
        validateFile(file);
        BuildingPermitApplication application = findApplicationDuCitizen(applicationId);
        if (application.getStatus() != ApplicationStatus.DRAFT
                && application.getStatus() != ApplicationStatus.SUBMITTED
                && application.getStatus() != ApplicationStatus.INCOMPLETE) {
            throw new BadRequestException(MessageKeys.DOCUMENT_UPLOAD_ONLY_BEFORE_TECHNICAL_VALIDATION);
        }

        String originalFileName = Objects.requireNonNullElse(file.getOriginalFilename(), FileConstants.DEFAULT_DOCUMENT_FILE_NAME);
        String storedFileName = UUID.randomUUID() + ReferenceConstants.SEPARATOR + originalFileName.replaceAll(FileConstants.FILE_NAME_SANITIZE_REGEX, FileConstants.FILE_NAME_REPLACEMENT);
        Path target = documentsDir.resolve(String.valueOf(application.getId())).resolve(storedFileName).normalize();
        if (!target.startsWith(documentsDir.normalize())) {
            throw new BadRequestException(MessageKeys.DOCUMENT_INVALID_FILE_NAME);
        }

        try {
            Files.createDirectories(target.getParent());
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new BadRequestException(MessageKeys.DOCUMENT_STORAGE_FAILED);
        }

        Document document = new Document();
        document.setFileName(originalFileName);
        document.setType(request.type());
        document.setComment(request.comment());
        document.setFilePath(target.toString());
        document.setContentType(file.getContentType());
        document.setUploadedAt(LocalDateTime.now());
        document.setFileSize(file.getSize());
        document.setValid(false);
        document.setApplication(application);

        Document sauvegarde = documentRepository.save(document);
        if (application.getDocuments() == null) {
            application.setDocuments(new java.util.ArrayList<>());
        }
        application.getDocuments().add(sauvegarde);
        submitIfComplete(application);
        return documentMapper.toResponse(sauvegarde);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> listApplicationDocuments(Long applicationId) {
        BuildingPermitApplication application = findApplicationDuCitizen(applicationId);
        return documentRepository.findByApplication(application).stream()
                .map(documentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Resource download(Long applicationId, Long documentId) {
        Document document = trouverDocumentDuCitizen(applicationId, documentId);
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
    public void delete(Long applicationId, Long documentId) {
        deleteDocument(trouverDocumentDuCitizen(applicationId, documentId));
    }

    @Override
    @Transactional
    public void delete(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.DOCUMENT_NOT_FOUND));
        deleteDocument(document);
    }

    private void deleteDocument(Document document) {
        BuildingPermitApplication application = findApplicationDuCitizen(document.getApplication().getId());
        if (application.getStatus() != ApplicationStatus.DRAFT
                && application.getStatus() != ApplicationStatus.SUBMITTED
                && application.getStatus() != ApplicationStatus.INCOMPLETE) {
            throw new BadRequestException(MessageKeys.DOCUMENT_DELETE_ONLY_BEFORE_TECHNICAL_VALIDATION);
        }
        documentRepository.delete(document);
    }

    private void submitIfComplete(BuildingPermitApplication application) {
        Set<DocumentType> typesDeposes = application.getDocuments().stream()
                .map(Document::getType)
                .collect(java.util.stream.Collectors.toSet());
        if (typesDeposes.containsAll(TYPES_REQUIS)) {
            application.setStatus(ApplicationStatus.SUBMITTED);
            application.setUpdatedAt(LocalDateTime.now());
            buildingPermitApplicationRepository.save(application);
        }
    }

    private BuildingPermitApplication findApplicationDuCitizen(Long id) {
        Citizen citizen = connectedCitizen();
        BuildingPermitApplication application = buildingPermitApplicationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND));
        if (!Objects.equals(application.getCitizen().getId(), citizen.getId())) {
            throw new ResourceNotFoundException(MessageKeys.APPLICATION_NOT_FOUND);
        }
        return application;
    }

    private Document trouverDocumentDuCitizen(Long applicationId, Long documentId) {
        BuildingPermitApplication application = findApplicationDuCitizen(applicationId);
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.DOCUMENT_NOT_FOUND));
        if (!Objects.equals(document.getApplication().getId(), application.getId())) {
            throw new ResourceNotFoundException(MessageKeys.DOCUMENT_NOT_FOUND);
        }
        return document;
    }

    private Citizen connectedCitizen() {
        User user = currentUserProvider.currentUser();
        if (user instanceof Citizen citizen) {
            return citizen;
        }
        throw new BadRequestException(MessageKeys.USER_NOT_CITIZEN);
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException(MessageKeys.DOCUMENT_FILE_REQUIRED);
        }
        if (file.getSize() > ValidationConstants.MAX_DOCUMENT_FILE_SIZE_BYTES) {
            throw new BadRequestException(MessageKeys.DOCUMENT_FILE_TOO_LARGE);
        }

        String originalFileName = Objects.requireNonNullElse(file.getOriginalFilename(), "");
        String extension = extension(originalFileName);
        String contentType = Objects.requireNonNullElse(file.getContentType(), "");
        if (!FileConstants.ALLOWED_DOCUMENT_EXTENSIONS.contains(extension) || !FileConstants.ALLOWED_DOCUMENT_CONTENT_TYPES.contains(contentType)) {
            throw new BadRequestException(MessageKeys.DOCUMENT_INVALID_FILE_FORMAT);
        }
    }

    private String extension(String lastNameFichier) {
        int index = lastNameFichier.lastIndexOf('.');
        if (index < 0 || index == lastNameFichier.length() - 1) {
            return "";
        }
        return lastNameFichier.substring(index + 1).toLowerCase(Locale.ROOT);
    }
}
