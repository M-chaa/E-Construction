package com.econstruction.dto.auth;

import com.econstruction.enums.Municipality;
import com.econstruction.enums.PreferredLanguage;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public record RegistrationRequest(
        @NotBlank(message = "{validation.first-name.required}") String firstName,
        @NotBlank(message = "{validation.last-name.required}") String lastName,
        @Email(message = "{validation.email.invalid}")
        @NotBlank(message = "{validation.email.required}") String email,
        @NotBlank(message = "{validation.password.required}") String password,
        String phone,
        @NotBlank(message = "{validation.cin.required}") String cin,
        @NotBlank(message = "{validation.address.required}") String address,
        @Past(message = "{validation.birth-date.past}")
        @NotNull(message = "{validation.birth-date.required}") LocalDate birthDate,
        @NotNull(message = "{validation.municipality.required}") Municipality municipality,
        PreferredLanguage preferredLanguage
) {
}
