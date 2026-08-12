package com.econstruction.service;

import com.econstruction.dto.user.PreferredLanguageResponse;

public interface UserService {

    PreferredLanguageResponse updateMyPreferredLanguage(String languageCode);
}
