package com.example.demo.service;

import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.entity.Role;
import com.example.demo.entity.RoleName;
import com.example.demo.entity.User;
import com.example.demo.repo.RoleRepository;
import com.example.demo.repo.UserRepository;
import com.example.demo.Exception.DuplicateResourceException;
import com.example.demo.config.JwtConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtConfig jwtConfig;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(AuthenticationManager authenticationManager,
                       CustomUserDetailsService userDetailsService,
                       JwtConfig jwtConfig,
                       UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtConfig = jwtConfig;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse login(LoginRequest request) {
        logger.info("Login attempt for email: {}", request.getEmail());

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            UserDetails userDetails = userDetailsService.loadUserByUsername(request.getEmail());
            String token = jwtConfig.generateToken(userDetails);

            User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
            List<String> roles = user.getRoles().stream()
                    .map(role -> role.getRolename().name())
                    .collect(Collectors.toList());

            logger.info("Login successful for email: {}, roles: {}", request.getEmail(), roles);
            return new AuthResponse(token, request.getEmail(), roles);

        } catch (BadCredentialsException ex) {
            logger.warn("Login failed for email: {} - Invalid credentials", request.getEmail());
            throw new BadCredentialsException("Invalid email or password");
        }
    }

    @Transactional
    public User register(RegisterRequest request) {
        logger.info("Register attempt for email: {}, username: {}", request.getEmail(), request.getUsername());

        if (userRepository.existsByEmail(request.getEmail())) {
            logger.warn("Registration failed - email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("Email already exists");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            logger.warn("Registration failed - username already exists: {}", request.getUsername());
            throw new DuplicateResourceException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .enabled(true)
                .build();

        Set<Role> roles = new HashSet<>();
        if (request.getRoles() == null || request.getRoles().isEmpty()) {
            Role defaultRole = roleRepository.findByRolename(RoleName.ROLE_EMPLOYEE)
                    .orElseThrow(() -> {
                        logger.error("Default role ROLE_EMPLOYEE not found");
                        return new RuntimeException("Default role not found");
                    });
            roles.add(defaultRole);
        } else {
            for (String roleName : request.getRoles()) {
                try {
                    RoleName rn = RoleName.valueOf(roleName);
                    Role role = roleRepository.findByRolename(rn)
                            .orElseThrow(() -> {
                                logger.error("Role not found: {}", roleName);
                                return new RuntimeException("Role not found: " + roleName);
                            });
                    roles.add(role);
                    logger.info("Assigned role: {} to user: {}", roleName, request.getEmail());
                } catch (IllegalArgumentException ex) {
                    logger.error("Invalid role name: {}", roleName);
                    throw new RuntimeException("Invalid role name: " + roleName);
                }
            }
        }
        user.setRoles(roles);

        User saved = userRepository.save(user);
        logger.info("User registered successfully: {}, id: {}", saved.getEmail(), saved.getId());
        return saved;
    }
}