package com.econstruction.service.impl;

import com.econstruction.constants.MessageKeys;
import com.econstruction.dto.auth.AuthenticationResponse;
import com.econstruction.dto.auth.LoginRequest;
import com.econstruction.dto.auth.RegistrationRequest;
import com.econstruction.entity.Citizen;
import com.econstruction.entity.User;
import com.econstruction.enums.PreferredLanguage;
import com.econstruction.enums.UserRole;
import com.econstruction.exception.BadRequestException;
import com.econstruction.repository.CitizenRepository;
import com.econstruction.repository.UserRepository;
import com.econstruction.security.CustomUserDetails;
import com.econstruction.security.JwtService;
import com.econstruction.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final CitizenRepository citizenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthenticationResponse register(RegistrationRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException(MessageKeys.AUTH_EMAIL_ALREADY_USED);
        }
        if (citizenRepository.existsByCin(request.cin())) {
            throw new BadRequestException(MessageKeys.AUTH_NATIONAL_ID_ALREADY_USED);
        }

        Citizen citizen = Citizen.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .phone(request.phone())
                .role(UserRole.CITIZEN)
                .preferredLanguage(request.preferredLanguage() == null
                        ? PreferredLanguage.FRENCH
                        : request.preferredLanguage())
                .createdAt(LocalDateTime.now())
                .cin(request.cin())
                .address(request.address())
                .birthDate(request.birthDate())
                .municipality(request.municipality())
                .build();

        Citizen sauvegarde = citizenRepository.save(citizen);
        String token = jwtService.generateToken(new CustomUserDetails(sauvegarde));
        return authenticationResponse(token, sauvegarde);
    }

    @Override
    public AuthenticationResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadRequestException(MessageKeys.SECURITY_INVALID_CREDENTIALS));
        String token = jwtService.generateToken(new CustomUserDetails(user));
        return authenticationResponse(token, user);
    }

    private AuthenticationResponse authenticationResponse(String token, User user) {
        PreferredLanguage preferredLanguage = user.getPreferredLanguage() == null
                ? PreferredLanguage.FRENCH
                : user.getPreferredLanguage();
        return new AuthenticationResponse(
                token,
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user instanceof Citizen citizen ? citizen.getMunicipality() : null,
                preferredLanguage,
                preferredLanguage.getCode()
        );
    }
}
