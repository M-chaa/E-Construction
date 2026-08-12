package com.econstruction.controller;

import com.econstruction.constants.ApiPaths;
import com.econstruction.dto.user.PreferredLanguageResponse;
import com.econstruction.dto.user.UpdatePreferredLanguageRequest;
import com.econstruction.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_USERS)
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PatchMapping(ApiPaths.USERS_ME_PREFERRED_LANGUAGE)
    public ResponseEntity<PreferredLanguageResponse> updateMyPreferredLanguage(
            @Valid @RequestBody UpdatePreferredLanguageRequest request
    ) {
        return ResponseEntity.ok(userService.updateMyPreferredLanguage(request.language()));
    }
}
