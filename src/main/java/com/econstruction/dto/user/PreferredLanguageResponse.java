package com.econstruction.dto.user;

import com.econstruction.enums.PreferredLanguage;

public record PreferredLanguageResponse(
        PreferredLanguage preferredLanguage,
        String languageCode,
        String message
) {
}
