package com.econstruction.mapper;

import com.econstruction.dto.application.BuildingPermitApplicationRequest;
import com.econstruction.dto.application.BuildingPermitApplicationResponse;
import com.econstruction.entity.BuildingPermitApplication;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", uses = {DocumentMapper.class, ReportMapper.class})
public interface BuildingPermitApplicationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reference", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "citizen", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "reports", ignore = true)
    BuildingPermitApplication toEntity(BuildingPermitApplicationRequest request);

    @Mapping(target = "citizenId", source = "citizen.id")
    @Mapping(target = "fullNameCitizen", expression = "java(application.getCitizen().getFirstName() + \" \" + application.getCitizen().getLastName())")
    BuildingPermitApplicationResponse toResponse(BuildingPermitApplication application);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "reference", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "citizen", ignore = true)
    @Mapping(target = "documents", ignore = true)
    @Mapping(target = "reports", ignore = true)
    void updateEntity(BuildingPermitApplicationRequest request, @MappingTarget BuildingPermitApplication application);
}
