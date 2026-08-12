package com.econstruction.controller;

import com.econstruction.constants.ApiPaths;
import com.econstruction.constants.FileConstants;
import com.econstruction.dto.document.DocumentRequest;
import com.econstruction.dto.document.DocumentResponse;
import com.econstruction.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping(value = ApiPaths.API_APPLICATION_DOCUMENTS, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> upload(
            @PathVariable Long id,
            @Valid @RequestPart(ApiPaths.PART_METADATA) DocumentRequest request,
            @RequestPart(ApiPaths.PART_FILE) MultipartFile file
    ) {
        return ResponseEntity.ok(documentService.upload(id, request, file));
    }

    @GetMapping(ApiPaths.API_APPLICATION_DOCUMENTS)
    public ResponseEntity<List<DocumentResponse>> listApplicationDocuments(@PathVariable Long id) {
        return ResponseEntity.ok(documentService.listApplicationDocuments(id));
    }

    @GetMapping(ApiPaths.API_APPLICATION_DOCUMENT_DOWNLOAD)
    public ResponseEntity<Resource> download(
            @PathVariable Long applicationId,
            @PathVariable Long documentId
    ) {
        Resource resource = documentService.download(applicationId, documentId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, FileConstants.ATTACHMENT_HEADER_PREFIX + resource.getFilename() + FileConstants.ATTACHMENT_HEADER_SUFFIX)
                .body(resource);
    }

    @DeleteMapping(ApiPaths.API_APPLICATION_DOCUMENT_BY_ID)
    public ResponseEntity<Void> deleteApplicationDocument(
            @PathVariable Long applicationId,
            @PathVariable Long documentId
    ) {
        documentService.delete(applicationId, documentId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(ApiPaths.API_DOCUMENT_BY_ID)
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        documentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
