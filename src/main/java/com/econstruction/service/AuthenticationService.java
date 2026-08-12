package com.econstruction.service;

import com.econstruction.dto.auth.AuthenticationResponse;
import com.econstruction.dto.auth.LoginRequest;
import com.econstruction.dto.auth.RegistrationRequest;

public interface AuthenticationService {

    AuthenticationResponse register(RegistrationRequest request);

    AuthenticationResponse login(LoginRequest request);
}
