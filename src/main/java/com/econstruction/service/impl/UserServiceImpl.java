package com.econstruction.service.impl;

import com.econstruction.constants.MessageKeys;
import com.econstruction.dto.user.PreferredLanguageResponse;
import com.econstruction.entity.User;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.BadRequestException;
import com.econstruction.exception.ResourceNotFoundException;
import com.econstruction.repository.UserRepository;
import com.econstruction.service.TranslationService;
import com.econstruction.service.UserService;
import com.econstruction.utils.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final CurrentUserProvider currentUserProvider;
    private final TranslationService translationService;

    @Override
    @Transactional
    public PreferredLanguageResponse updateMyPreferredLanguage(String languageCode) {
        User principal = currentUserProvider.currentUser();
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.USER_NOT_FOUND));

        PreferredLanguage preferredLanguage;
        try {
            preferredLanguage = PreferredLanguage.fromCode(languageCode);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(MessageKeys.PREFERRED_LANGUAGE_INVALID);
        }

        user.setPreferredLanguage(preferredLanguage);
        userRepository.save(user);

        return new PreferredLanguageResponse(
                preferredLanguage,
                preferredLanguage.getCode(),
                translationService.translate(MessageKeys.PREFERRED_LANGUAGE_UPDATED)
        );
    }
}
