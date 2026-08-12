package com.econstruction.dto.auth;

import com.econstruction.enums.Municipality;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.enums.UserRole;

public record AuthenticationResponse(
        String token,
        Long userId,
        String email,
        UserRole role,
        Municipality municipality,
        PreferredLanguage preferredLanguage,
        String languageCode
) {
}
