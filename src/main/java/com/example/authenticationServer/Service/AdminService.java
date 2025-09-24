package com.example.authenticationServer.Service;

import com.example.authenticationServer.dto.UserResponse;
import com.example.authenticationServer.dto.MessageResponse;
import com.example.authenticationServer.Entity.User;
import com.example.authenticationServer.Repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminService {

    private static final Logger logger = LoggerFactory.getLogger(AdminService.class);

    @Autowired
    private UserRepository userRepository;

    public ResponseEntity<?> getAllUsers(Pageable pageable) {
        try {
            Page<User> usersPage = userRepository.findAllActiveUsers(pageable);

            List<UserResponse> userResponses = usersPage.getContent().stream()
                    .map(user -> new UserResponse(
                            user.getId(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getEmail(),
                            user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toList()),
                            user.getIsActive(),
                            user.getLastLogin(),
                            user.getCreatedAt(),
                            user.getUpdatedAt()
                    ))
                    .collect(Collectors.toList());

            Map<String, Object> response = new HashMap<>();
            response.put("users", userResponses);
            response.put("currentPage", usersPage.getNumber());
            response.put("totalItems", usersPage.getTotalElements());
            response.put("totalPages", usersPage.getTotalPages());
            response.put("pageSize", usersPage.getSize());

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error fetching users: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Failed to fetch users!"));
        }
    }

    public ResponseEntity<?> getUserById(Long userId) {
        try {
            User user = userRepository.findById(userId)
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Error: User not found!"));
            }

            UserResponse userResponse = new UserResponse(
                    user.getId(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail(),
                    user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toList()),
                    user.getIsActive(),
                    user.getLastLogin(),
                    user.getCreatedAt(),
                    user.getUpdatedAt()
            );

            return ResponseEntity.ok(Map.of("user", userResponse));

        } catch (Exception e) {
            logger.error("Error fetching user by ID: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Failed to fetch user!"));
        }
    }

    public ResponseEntity<?> updateUserStatus(Long userId, Boolean active) {
        try {
            User user = userRepository.findById(userId)
                    .orElse(null);

            if (user == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse("Error: User not found!"));
            }

            user.setIsActive(active);
            userRepository.save(user);

            return ResponseEntity.ok(new MessageResponse("User status updated successfully!"));

        } catch (Exception e) {
            logger.error("Error updating user status: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Failed to update user status!"));
        }
    }

    public ResponseEntity<?> getSystemStats() {
        try {
            long totalUsers = userRepository.count();
            long activeUsers = userRepository.findAllActiveUsers(Pageable.unpaged()).getTotalElements();

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalUsers", totalUsers);
            stats.put("activeUsers", activeUsers);
            stats.put("inactiveUsers", totalUsers - activeUsers);

            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            logger.error("Error fetching system stats: ", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new MessageResponse("Error: Failed to fetch system statistics!"));
        }
    }
}
