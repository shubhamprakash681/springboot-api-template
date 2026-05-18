package com.shubhamp.rest_api_template.service;

import java.util.Optional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shubhamp.rest_api_template.dtos.AuthResponse;
import com.shubhamp.rest_api_template.dtos.LoginRequest;
import com.shubhamp.rest_api_template.dtos.RefreshTokenRequest;
import com.shubhamp.rest_api_template.dtos.RegisterRequest;
import com.shubhamp.rest_api_template.entity.Role;
import com.shubhamp.rest_api_template.entity.User;
import com.shubhamp.rest_api_template.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;
        private final AuthenticationManager authenticationManager;

        public String register(RegisterRequest request) {
                Optional<User> isUserExists = userRepository.findByUsername(request.getUsername().toLowerCase());
                if (isUserExists.isPresent() && isUserExists.get() != null)
                        throw new RuntimeException(
                                        "Username already exists");

                User user = User.builder().username(request.getUsername().toLowerCase())
                                .password(
                                                passwordEncoder.encode(request.getPassword()))
                                .role(request.getRole() == null ? Role.USER : request.getRole())
                                .build();

                if (user == null)
                        throw new RuntimeException(
                                        "Failed to create User");

                userRepository.save(user);

                return "User Registered";
        }

        public AuthResponse login(LoginRequest request) {
                authenticationManager.authenticate(
                                new UsernamePasswordAuthenticationToken(
                                                request.getUsername(),
                                                request.getPassword()));

                User user = userRepository
                                .findByUsername(request.getUsername())
                                .orElseThrow();

                String accessToken = jwtService.generateAccessToken(
                                user.getUsername(),
                                user.getRole().name());

                String refreshToken = jwtService.generateRefreshToken(
                                user.getUsername());

                return new AuthResponse(
                                accessToken,
                                refreshToken);
        }

        public AuthResponse refreshToken(
                        RefreshTokenRequest request) {

                String refreshToken = request.getRefreshToken();

                if (!jwtService.validateToken(refreshToken)
                                || !jwtService.isRefreshToken(refreshToken)) {

                        throw new RuntimeException(
                                        "Invalid Refresh Token");
                }

                String username = jwtService.extractUsername(refreshToken);

                User user = userRepository
                                .findByUsername(username)
                                .orElseThrow();

                String newAccessToken = jwtService.generateAccessToken(
                                user.getUsername(),
                                user.getRole().name());

                return new AuthResponse(
                                newAccessToken,
                                refreshToken);
        }

}
