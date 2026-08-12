package com.econstruction.controller;

import com.econstruction.constants.ApiPaths;
import com.econstruction.dto.auth.AuthenticationResponse;
import com.econstruction.dto.auth.LoginRequest;
import com.econstruction.dto.auth.RegistrationRequest;
import com.econstruction.service.AuthenticationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPaths.API_AUTH)
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authentificationService;

    @PostMapping(ApiPaths.AUTH_REGISTER)
    public ResponseEntity<AuthenticationResponse> register(@Valid @RequestBody RegistrationRequest request) {
        return ResponseEntity.ok(authentificationService.register(request));
    }

    @PostMapping(ApiPaths.AUTH_LOGIN)
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authentificationService.login(request));
    }
}
