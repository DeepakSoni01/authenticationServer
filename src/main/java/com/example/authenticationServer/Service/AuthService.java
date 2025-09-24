package com.example.authenticationServer.Service;

import com.example.authenticationServer.dto.*;
import com.example.authenticationServer.Entity.*;
import com.example.authenticationServer.Repository.*;
import com.example.authenticationServer.Security.JwtUtils;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    UserRepository userRepository;

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    RefreshTokenRepository refreshTokenRepository;

    @Autowired
    PasswordEncoder encoder;

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    RefreshTokenService refreshTokenService;

    public ResponseEntity<?> registerUser(SignUpRequest signUpRequest) {
        try {
            // Check if email already exists
            if (userRepository.existsByEmail(signUpRequest.getEmail())) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse("Error: Email is already taken!"));
            }

            // Create new user account
            User user = new User(signUpRequest.getFirstName(),
                    signUpRequest.getLastName(),
                    signUpRequest.getEmail(),
                    encoder.encode(signUpRequest.getPassword()));

            String strRole = signUpRequest.getRole();
            Set<Role> roles = new HashSet<>();

            if (strRole == null || strRole.isEmpty()) {
                Role userRole = roleRepository.findByName(RoleName.USER)
                        .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                roles.add(userRole);
            } else {
                if (strRole.equalsIgnoreCase("admin")) {
                    Role adminRole = roleRepository.findByName(RoleName.ADMIN)
                            .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                    roles.add(adminRole);
                } else {
                    Role userRole = roleRepository.findByName(RoleName.USER)
                            .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                    roles.add(userRole);
                }
            }

            user.setRoles(roles);
            User savedUser = userRepository.save(user);

            // Generate tokens
            String accessToken = jwtUtils.generateAccessTokenFromUser(savedUser);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(savedUser.getId());

            List<String> roleNames = savedUser.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toList());

            JwtResponse jwtResponse = new JwtResponse(accessToken,
                    refreshToken.getToken(),
                    savedUser.getId(),
                    savedUser.getEmail(),
                    savedUser.getFirstName(),
                    savedUser.getLastName(),
                    roleNames,
                    jwtUtils.getJwtAccessTokenExpiration());

            logger.info("User registered successfully: {}", savedUser.getEmail());

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "message", "User registered successfully!",
                    "user", jwtResponse
            ));

        } catch (Exception e) {
            logger.error("Error during user registration: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Registration failed. Please try again."));
        }
    }

    public ResponseEntity<?> authenticateUser(LoginRequest loginRequest) {
        try {
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String jwt = jwtUtils.generateAccessToken(authentication);

            User userDetails = (User) authentication.getPrincipal();

            // Update last login
            userDetails.setLastLogin(LocalDateTime.now());
            userRepository.save(userDetails);

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(item -> item.getAuthority())
                    .map(role -> role.replace("ROLE_", ""))
                    .collect(Collectors.toList());

            RefreshToken refreshToken = refreshTokenService.createRefreshToken(userDetails.getId());

            JwtResponse jwtResponse = new JwtResponse(jwt,
                    refreshToken.getToken(),
                    userDetails.getId(),
                    userDetails.getEmail(),
                    userDetails.getFirstName(),
                    userDetails.getLastName(),
                    roles,
                    jwtUtils.getJwtAccessTokenExpiration());

            logger.info("User logged in successfully: {}", userDetails.getEmail());

            return ResponseEntity.ok(Map.of(
                    "message", "Login successful!",
                    "user", jwtResponse
            ));

        } catch (Exception e) {
            logger.error("Error during authentication: ", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new MessageResponse("Error: Invalid credentials!"));
        }
    }

    public ResponseEntity<?> refreshToken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        Optional<RefreshToken> refreshTokenOpt = refreshTokenService.findByToken(requestRefreshToken);

        if (refreshTokenOpt.isPresent()) {
            RefreshToken refreshToken = refreshTokenService.verifyExpiration(refreshTokenOpt.get());
            User user = refreshToken.getUser();

            String token = jwtUtils.generateAccessTokenFromUser(user);
            RefreshToken newRefreshToken = refreshTokenService.createRefreshToken(user.getId());

            // Delete old refresh token
            refreshTokenService.deleteByToken(requestRefreshToken);

            return ResponseEntity.ok(new TokenRefreshResponse(token,
                    newRefreshToken.getToken(),
                    jwtUtils.getJwtAccessTokenExpiration()));
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new MessageResponse("Refresh token is not in database!"));
        }
    }

    public ResponseEntity<?> logoutUser(LogOutRequest logOutRequest) {
        try {
            refreshTokenService.deleteByToken(logOutRequest.getRefreshToken());
            return ResponseEntity.ok(new MessageResponse("Log out successful!"));
        } catch (Exception e) {
            logger.error("Error during logout: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Logout failed!"));
        }
    }

    public ResponseEntity<?> getCurrentUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User userDetails = (User) authentication.getPrincipal();

            List<String> roles = userDetails.getRoles().stream()
                    .map(role -> role.getName().name())
                    .collect(Collectors.toList());

            UserResponse userResponse = new UserResponse(
                    userDetails.getId(),
                    userDetails.getFirstName(),
                    userDetails.getLastName(),
                    userDetails.getEmail(),
                    roles,
                    userDetails.getIsActive(),
                    userDetails.getLastLogin(),
                    userDetails.getCreatedAt(),
                    userDetails.getUpdatedAt()
            );

            return ResponseEntity.ok(Map.of("user", userResponse));

        } catch (Exception e) {
            logger.error("Error getting current user: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Failed to get user profile!"));
        }
    }

    public ResponseEntity<?> verifyToken(TokenVerificationRequest request) {
        try {
            String token = request.getToken();

            if (!jwtUtils.validateJwtToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("valid", false, "message", "Invalid token"));
            }

            Claims claims = jwtUtils.getClaimsFromJwtToken(token);
            String email = claims.getSubject();

            User user = userRepository.findByEmail(email)
                    .orElse(null);

            if (user == null || !user.getIsActive()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("valid", false, "message", "User not found or inactive"));
            }

            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) claims.get("roles");

            TokenVerificationResponse response = new TokenVerificationResponse(
                    true,
                    user.getId(),
                    user.getEmail(),
                    user.getFirstName(),
                    user.getLastName(),
                    roles,
                    claims.getExpiration(),
                    claims.getIssuedAt()
            );

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error verifying token: ", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("valid", false, "message", "Token verification failed"));
        }
    }
}