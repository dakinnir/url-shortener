package com.dakinnir.authservice.service;

import com.dakinnir.authservice.dao.AuthResponse;
import com.dakinnir.authservice.dao.LoginRequest;
import com.dakinnir.authservice.dao.RegisterRequest;
import com.dakinnir.authservice.exception.EmailAlreadyExistsException;
import com.dakinnir.authservice.exception.InvalidEmailPasswordException;
import com.dakinnir.authservice.exception.UserNotFoundException;
import com.dakinnir.authservice.model.AuthUser;
import com.dakinnir.authservice.model.Role;
import com.dakinnir.authservice.repository.AuthUserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (authUserRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException("Email already exists");
        }

        // Create new user with encoded password
        AuthUser user = AuthUser.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .enabled(true)
                .build();
        authUserRepository.save(user);

        // Generate JWT for immediate login after registration
        String jwt = jwtService.generateToken(user) ;
        return AuthResponse.builder()
                .token(jwt)
                .status(201)
                .message("User registered successfully")
                .build();
    }

    @Transactional
    public AuthResponse authenticate(LoginRequest loginRequest) {
        AuthUser foundUser = authUserRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UserNotFoundException("Invalid email or password"));

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            throw new InvalidEmailPasswordException("Invalid email or password");
        }


        // Generate a JWT token (this is just a placeholder, implement your JWT logic here)
        String generatedToken = jwtService.generateToken(foundUser);

        return AuthResponse.builder()
                .token(generatedToken)
                .status(HttpStatus.OK.value())
                .message("Login was successful")
                .build();
    }
}
