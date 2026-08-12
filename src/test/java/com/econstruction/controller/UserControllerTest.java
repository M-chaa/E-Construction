package com.econstruction.controller;

import com.econstruction.dto.user.PreferredLanguageResponse;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.security.CustomUserDetailsService;
import com.econstruction.security.JwtService;
import com.econstruction.service.TranslationService;
import com.econstruction.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private TranslationService translationService;

    @MockBean
    private JwtService jwtService;

    @MockBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    @WithMockUser
    void updatesPreferredLanguageForAuthenticatedUser() throws Exception {
        when(userService.updateMyPreferredLanguage("ar"))
                .thenReturn(new PreferredLanguageResponse(
                        PreferredLanguage.ARABIC,
                        "ar",
                        "تم تحديث اللغة المفضلة."
                ));

        mockMvc.perform(patch("/api/users/me/preferred-language")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"language":"ar"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.preferredLanguage").value("ARABIC"))
                .andExpect(jsonPath("$.languageCode").value("ar"));
    }

    @Test
    @WithMockUser
    void rejectsUnsupportedLanguage() throws Exception {
        mockMvc.perform(patch("/api/users/me/preferred-language")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"language":"en"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnauthenticatedUser() throws Exception {
        mockMvc.perform(patch("/api/users/me/preferred-language")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"language":"ar"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
