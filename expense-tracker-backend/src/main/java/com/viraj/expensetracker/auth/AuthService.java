package com.viraj.expensetracker.auth;

import com.viraj.expensetracker.auth.dto.AuthResponse;
import com.viraj.expensetracker.auth.dto.LoginRequest;
import com.viraj.expensetracker.auth.dto.RegisterRequest;
import com.viraj.expensetracker.auth.dto.UserResponse;
import com.viraj.expensetracker.common.exception.BadRequestException;
import com.viraj.expensetracker.security.JwtService;
import com.viraj.expensetracker.user.User;
import com.viraj.expensetracker.user.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BadRequestException("Email is already registered");
        }

        User user = userRepository.save(new User(
                request.name().trim(),
                normalizedEmail,
                passwordEncoder.encode(request.password())
        ));
        UserDetails principal = org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities("ROLE_USER")
                .build();
        return toAuthResponse(user, jwtService.generateToken(principal));
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password())
        );
        UserDetails principal = (UserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmailIgnoreCase(principal.getUsername())
                .orElseThrow(() -> new BadRequestException("User profile is missing"));
        return toAuthResponse(user, jwtService.generateToken(principal));
    }

    private AuthResponse toAuthResponse(User user, String token) {
        return new AuthResponse(token, "Bearer", new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getCreatedAt()));
    }
}
