package com.iset.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.iset.DTO.CreateNotificationRequest;
import com.iset.DTO.NotificationDTO;
import com.iset.repository.UserRepository;
import com.iset.service.NotificationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    private final NotificationService notificationService;
    private final UserRepository userRepository;
    
    public NotificationController(NotificationService notificationService, UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }
    
    private Long extractUserIdFromToken(Jwt jwt) {
        // Try to get email from JWT
        String email = jwt.getClaim("email");
        String preferredUsername = jwt.getClaim("preferred_username");
        
        if (email == null && preferredUsername != null) {
            email = preferredUsername;
        }
        
        if (email == null) {
            System.err.println("No email found in JWT token");
            return null;
        }
        
        // Look up user by email to get their ID
        try {
            return userRepository.findByEmail(email)
                    .map(user -> user.getId())
                    .orElse(null);
        } catch (Exception e) {
            System.err.println("Error looking up user by email: " + e.getMessage());
            return null;
        }
    }

    private boolean isAdmin(Jwt jwt) {
        try {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess != null) {
                List<String> roles = (List<String>) realmAccess.get("roles");
                return roles != null && roles.contains("ADMIN");
            }
        } catch (Exception e) {
            System.err.println("Error checking admin role: " + e.getMessage());
        }
        return false;
    }
    

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        try {
            NotificationDTO notification = notificationService.createNotification(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(notification);
        } catch (Exception e) {
            System.err.println("Error creating notification: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    

    @GetMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificationDTO>> getNotificationsByUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            // Verify user is accessing their own notifications (unless admin)
            Long userIdFromToken = extractUserIdFromToken(jwt);
            boolean isAdminUser = isAdmin(jwt);
            
            if (userIdFromToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            if (!isAdminUser && !userId.equals(userIdFromToken)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            List<NotificationDTO> notifications = notificationService.getNotificationsByUserId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            System.err.println("Error getting notifications by user: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get current user's notifications - Using JWT token
     */
    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificationDTO>> getMyNotifications(
            @AuthenticationPrincipal Jwt jwt) {
        try {
            Long userId = extractUserIdFromToken(jwt);
            
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            List<NotificationDTO> notifications = notificationService.getNotificationsByUserId(userId);
            return ResponseEntity.ok(notifications);
        } catch (Exception e) {
            System.err.println("Error getting my notifications: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Get notification by ID - Users can only access their own notifications
     */
    @GetMapping("/{notificationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<NotificationDTO> getNotificationById(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            Long userIdFromToken = extractUserIdFromToken(jwt);
            
            if (userIdFromToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            NotificationDTO notification = notificationService.getNotificationById(notificationId);
            boolean isAdminUser = isAdmin(jwt);
            
            // Verify user owns this notification or is admin
            if (!notification.getUserId().equals(userIdFromToken) && !isAdminUser) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            return ResponseEntity.ok(notification);
        } catch (RuntimeException e) {
            System.err.println("Error getting notification by ID: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Delete single notification - Users can only delete their own notifications
     */
    @DeleteMapping("/{notificationId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteNotification(
            @PathVariable Long notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            Long userIdFromToken = extractUserIdFromToken(jwt);
            
            if (userIdFromToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            NotificationDTO notification = notificationService.getNotificationById(notificationId);
            boolean isAdminUser = isAdmin(jwt);
            
            // Verify user owns this notification or is admin
            if (!notification.getUserId().equals(userIdFromToken) && !isAdminUser) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            notificationService.deleteNotification(notificationId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            System.err.println("Error deleting notification: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Delete all notifications for a user - Users can only delete their own notifications
     */
    @DeleteMapping("/user/{userId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteAllNotificationsByUser(
            @PathVariable Long userId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            Long userIdFromToken = extractUserIdFromToken(jwt);
            boolean isAdminUser = isAdmin(jwt);
            
            if (userIdFromToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // Verify user is deleting their own notifications (unless admin)
            if (!isAdminUser && !userId.equals(userIdFromToken)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            notificationService.deleteAllNotificationsByUserId(userId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            System.err.println("Error deleting all notifications by user: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * Delete all my notifications - Using JWT token
     */
    @DeleteMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> deleteMyNotifications(@AuthenticationPrincipal Jwt jwt) {
        try {
            Long userId = extractUserIdFromToken(jwt);
            
            if (userId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            notificationService.deleteAllNotificationsByUserId(userId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            System.err.println("Error deleting my notifications: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}