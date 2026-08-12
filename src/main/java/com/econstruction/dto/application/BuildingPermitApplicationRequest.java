package com.econstruction.dto.application;

import com.econstruction.constants.ValidationConstants;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record BuildingPermitApplicationRequest(
        @NotBlank(message = "{validation.project-description.required}")
        @Size(max = ValidationConstants.PROJECT_DESCRIPTION_MAX_LENGTH, message = "{validation.project-description.max-size}")
        String projectDescription,
        @NotBlank(message = "{validation.land-address.required}") String landAddress,
        @NotNull(message = "{validation.land-area.required}")
        @DecimalMin(value = ValidationConstants.LAND_AREA_MIN_VALUE, message = "{validation.land-area.minimum}")
        BigDecimal landArea,
        @NotBlank(message = "{validation.work-type.required}") String workType
) {
}
