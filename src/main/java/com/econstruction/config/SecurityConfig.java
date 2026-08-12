package com.econstruction.config;

import com.econstruction.constants.ApiPaths;
import com.econstruction.constants.SecurityConstants;
import com.econstruction.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, exception) ->
                                response.sendError(HttpServletResponse.SC_UNAUTHORIZED))
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(ApiPaths.API_AUTH + SecurityConstants.ALL_SUB_PATHS, SecurityConstants.SWAGGER_API_DOCS, SecurityConstants.SWAGGER_UI, SecurityConstants.SWAGGER_UI_HTML).permitAll()
                        .requestMatchers(ApiPaths.API_DEBUG_MAIL + SecurityConstants.ALL_SUB_PATHS).hasRole(SecurityConstants.ROLE_SECRETARY)
                        .requestMatchers(ApiPaths.API_TECHNICAL_AGENT + SecurityConstants.ALL_SUB_PATHS).hasRole(SecurityConstants.ROLE_TECHNICAL_AGENT)
                        .requestMatchers(ApiPaths.API_SECRETARY + SecurityConstants.ALL_SUB_PATHS).hasRole(SecurityConstants.ROLE_SECRETARY)
                        .requestMatchers(ApiPaths.API_APPLICATIONS_TECHNICAL_AGENTS + SecurityConstants.ALL_SUB_PATHS).hasRole(SecurityConstants.ROLE_TECHNICAL_AGENT)
                        .requestMatchers(ApiPaths.API_APPLICATIONS_SECRETARIES + SecurityConstants.ALL_SUB_PATHS).hasRole(SecurityConstants.ROLE_SECRETARY)
                        .requestMatchers(ApiPaths.API_APPLICATIONS + SecurityConstants.ALL_SUB_PATHS, ApiPaths.API_DOCUMENTS + SecurityConstants.ALL_SUB_PATHS).hasRole(SecurityConstants.ROLE_CITIZEN)
                        .anyRequest().authenticated()
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
