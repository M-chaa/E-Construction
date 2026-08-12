package com.econstruction.mapper;

import com.econstruction.dto.report.ReportResponse;
import com.econstruction.entity.Report;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    @Mapping(target = "languageCode", source = "language.code")
    ReportResponse toResponse(Report report);
}
