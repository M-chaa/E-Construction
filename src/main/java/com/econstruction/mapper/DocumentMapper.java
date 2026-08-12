package com.econstruction.mapper;

import com.econstruction.dto.document.DocumentResponse;
import com.econstruction.entity.Document;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    DocumentResponse toResponse(Document document);
}
