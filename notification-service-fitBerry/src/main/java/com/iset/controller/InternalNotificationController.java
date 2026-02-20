package com.iset.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.iset.DTO.CreateNotificationRequest;
import com.iset.DTO.NotificationDTO;
import com.iset.service.NotificationService;

import jakarta.validation.Valid;

import java.util.Map;

/**
 * Contrôleur pour les notifications internes (inter-services)
 * Endpoints publics accessibles uniquement depuis le réseau interne
 */
@RestController
@RequestMapping("/api/notifications/internal")
public class InternalNotificationController {
    
    private final NotificationService notificationService;
    
    public InternalNotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }
    
    /**
     * Créer une notification depuis un autre microservice
     * Endpoint PUBLIC pour les appels inter-services
     * 
     * ⚠️ IMPORTANT: En production, utiliser un API Gateway pour restreindre
     * l'accès à ce endpoint aux services internes uniquement
     */
    @PostMapping
    public ResponseEntity<?> createInternalNotification(
            @Valid @RequestBody CreateNotificationRequest request) {
        try {
            NotificationDTO notification = notificationService.createNotification(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(notification);
        } catch (Exception e) {
            System.err.println("Erreur lors de la création de la notification interne: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", e.getMessage()));
        }
    }
    
    /**
     * Health check pour les services internes
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "notification-service-internal"
        ));
    }
}