package com.econstruction.constants;

import java.util.Set;

public final class FileConstants {

    public static final String DEFAULT_DOCUMENT_FILE_NAME = "document";
    public static final String ATTACHMENT_HEADER_PREFIX = "attachment; filename=\"";
    public static final String ATTACHMENT_HEADER_SUFFIX = "\"";
    public static final String FILE_NAME_SANITIZE_REGEX = "[^a-zA-Z0-9._-]";
    public static final String FILE_NAME_REPLACEMENT = "_";
    public static final String PDF_EXTENSION = ".pdf";
    public static final String EXTENSION_PDF = "pdf";
    public static final String EXTENSION_JPG = "jpg";
    public static final String EXTENSION_JPEG = "jpeg";
    public static final String EXTENSION_PNG = "png";
    public static final String CONTENT_TYPE_APPLICATION_PDF = "application/pdf";
    public static final String CONTENT_TYPE_IMAGE_JPEG = "image/jpeg";
    public static final String CONTENT_TYPE_IMAGE_PNG = "image/png";
    public static final Set<String> ALLOWED_DOCUMENT_EXTENSIONS = Set.of(
            EXTENSION_PDF,
            EXTENSION_JPG,
            EXTENSION_JPEG,
            EXTENSION_PNG
    );
    public static final Set<String> ALLOWED_DOCUMENT_CONTENT_TYPES = Set.of(
            CONTENT_TYPE_APPLICATION_PDF,
            CONTENT_TYPE_IMAGE_JPEG,
            CONTENT_TYPE_IMAGE_PNG
    );

    private FileConstants() {
    }
}
