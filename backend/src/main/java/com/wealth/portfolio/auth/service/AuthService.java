package com.wealth.portfolio.auth.service;

import com.wealth.portfolio.auth.dto.AuthResponse;
import com.wealth.portfolio.auth.dto.LoginRequest;
import com.wealth.portfolio.auth.dto.RegisterRequest;
import com.wealth.portfolio.audit.service.ActivityService;
import com.wealth.portfolio.common.exception.ConflictException;
import com.wealth.portfolio.common.exception.ResourceNotFoundException;
import com.wealth.portfolio.common.security.JwtService;
import com.wealth.portfolio.user.dto.UserProfileResponse;
import com.wealth.portfolio.user.model.AppUser;
import com.wealth.portfolio.user.model.UserRole;
import com.wealth.portfolio.user.repository.UserRepository;
import java.util.Locale;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;
    private final ActivityService activityService;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        UserDetailsService userDetailsService,
        JwtService jwtService,
        ActivityService activityService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtService = jwtService;
        this.activityService = activityService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ConflictException("A user with this email already exists");
        }

        AppUser user = new AppUser();
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.USER);

        AppUser saved = userRepository.save(user);
        activityService.record(saved.getId().toString(), "USER_REGISTERED", "USER", saved.getId().toString(), Map.of("email", saved.getEmail()));

        return issueToken(saved);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String normalizedEmail = normalizeEmail(request.email());
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(normalizedEmail, request.password()));
        AppUser user = findByEmail(normalizedEmail);
        activityService.record(user.getId().toString(), "USER_LOGIN", "USER", user.getId().toString(), Map.of("email", user.getEmail()));
        return issueToken(user);
    }

    @Transactional(readOnly = true)
    public UserProfileResponse currentUser(String email) {
        return UserProfileResponse.from(findByEmail(email));
    }

    private AuthResponse issueToken(AppUser user) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, "Bearer", jwtService.expirationSeconds(), UserProfileResponse.from(user));
    }

    private AppUser findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
