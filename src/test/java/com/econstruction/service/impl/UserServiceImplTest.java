package com.econstruction.service.impl;

import com.econstruction.constants.MessageKeys;
import com.econstruction.dto.user.PreferredLanguageResponse;
import com.econstruction.entity.User;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.exception.BadRequestException;
import com.econstruction.repository.UserRepository;
import com.econstruction.service.TranslationService;
import com.econstruction.utils.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CurrentUserProvider currentUserProvider;

    @Mock
    private TranslationService translationService;

    @Mock
    private User user;

    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        userService = new UserServiceImpl(userRepository, currentUserProvider, translationService);
        when(currentUserProvider.currentUser()).thenReturn(user);
        when(user.getId()).thenReturn(7L);
        when(userRepository.findById(7L)).thenReturn(Optional.of(user));
        lenient().when(translationService.translate(MessageKeys.PREFERRED_LANGUAGE_UPDATED))
                .thenReturn("updated");
    }

    @Test
    void updatesConnectedUserLanguageToArabic() {
        PreferredLanguageResponse response = userService.updateMyPreferredLanguage("ar");

        verify(user).setPreferredLanguage(PreferredLanguage.ARABIC);
        verify(userRepository).save(user);
        assertEquals(PreferredLanguage.ARABIC, response.preferredLanguage());
        assertEquals("ar", response.languageCode());
    }

    @Test
    void updatesConnectedUserLanguageToFrench() {
        PreferredLanguageResponse response = userService.updateMyPreferredLanguage("fr");

        verify(user).setPreferredLanguage(PreferredLanguage.FRENCH);
        verify(userRepository).save(user);
        assertEquals(PreferredLanguage.FRENCH, response.preferredLanguage());
        assertEquals("fr", response.languageCode());
    }

    @Test
    void usesFrenchWhenLegacyLanguageCodeIsNull() {
        PreferredLanguageResponse response = userService.updateMyPreferredLanguage(null);

        verify(user).setPreferredLanguage(PreferredLanguage.FRENCH);
        assertEquals(PreferredLanguage.FRENCH, response.preferredLanguage());
    }

    @Test
    void rejectsUnsupportedLanguage() {
        assertThrows(
                BadRequestException.class,
                () -> userService.updateMyPreferredLanguage("en")
        );

        verify(user, never()).setPreferredLanguage(org.mockito.ArgumentMatchers.any());
        verify(userRepository, never()).save(user);
    }
}
