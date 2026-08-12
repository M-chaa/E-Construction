package com.econstruction.service;

import com.econstruction.dto.document.DocumentRequest;
import com.econstruction.dto.document.DocumentResponse;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {

    DocumentResponse upload(Long applicationId, DocumentRequest request, MultipartFile file);

    List<DocumentResponse> listApplicationDocuments(Long applicationId);

    Resource download(Long applicationId, Long documentId);

    void delete(Long applicationId, Long documentId);

    void delete(Long documentId);
}
