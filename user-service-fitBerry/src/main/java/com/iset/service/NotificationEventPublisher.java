package com.iset.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import com.iset.DTO.CreateNotificationRequest;
import com.iset.entity.User;
import com.iset.repository.UserRepository;

import java.util.List;
import java.util.Map;

/**
 * Service pour publier des notifications vers le Notification Service
 * Utilisé par tous les microservices pour créer des notifications
 */
@Service
public class NotificationEventPublisher {
    
    private final RestTemplate restTemplate;
    private final UserRepository userRepository;
    private static final String NOTIFICATION_SERVICE_URL = "http://notification-service-fitberry/api/notifications/internal";
    
    public NotificationEventPublisher(RestTemplate restTemplate, UserRepository userRepository) {
        this.restTemplate = restTemplate;
        this.userRepository = userRepository;
    }
    
    /**
     * Publier une notification d'inscription avec notification aux admins
     */
    public void publishUserRegistrationNotification(Long userId, String email, String role) {
        try {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(userId);
            request.setDescription(String.format(
                "Bienvenue sur FitBerry! Votre compte %s a été créé avec succès. Email: %s", 
                role, email
            ));
            
            sendNotification(request);
            
            // ✅ Notification pour tous les admins - pas de hardcoding
            notifyAllAdmins(email, role);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification d'inscription: " + e.getMessage());
        }
    }
    
    /**
     * ✅ NOUVELLE MÉTHODE: Notifier TOUS les admins sans hardcoding
     * Récupère tous les utilisateurs avec le rôle ADMIN et envoie une notification à chacun
     */
    private void notifyAllAdmins(String email, String role) {
        try {
            // Récupérer tous les admins depuis la base de données
            List<User> admins = userRepository.findByRole(User.Role.ADMIN);
            
            if (admins.isEmpty()) {
                System.out.println("Aucun administrateur trouvé pour recevoir la notification");
                return;
            }
            
            String adminMessage = String.format(
                "Nouvel utilisateur inscrit: %s (Rôle: %s)", 
                email, role
            );
            
            // Envoyer une notification à chaque admin
            for (User admin : admins) {
                try {
                    CreateNotificationRequest adminNotif = new CreateNotificationRequest();
                    adminNotif.setUserId(admin.getId());
                    adminNotif.setDescription(adminMessage);
                    
                    sendNotification(adminNotif);
                    System.out.println("Notification envoyée à l'admin: " + admin.getEmail());
                } catch (Exception e) {
                    System.err.println("Erreur lors de l'envoi de la notification à l'admin " + admin.getEmail() + ": " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des admins: " + e.getMessage());
        }
    }
    
    /**
     * Publier une notification de connexion
     */
    public void publishUserLoginNotification(Long userId, String email) {
        try {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(userId);
            request.setDescription(String.format(
                "Connexion réussie à votre compte FitBerry. Bienvenue %s!", 
                email
            ));
            
            sendNotification(request);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification de connexion: " + e.getMessage());
        }
    }
    
    /**
     * Publier une notification de création d'article (nutritionniste)
     */
    public void publishArticleCreationNotification(Long nutritionnisteId, String titre) {
        try {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(nutritionnisteId);
            request.setDescription(String.format(
                "Votre article '%s' a été publié avec succès!", 
                titre
            ));
            
            sendNotification(request);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification d'article: " + e.getMessage());
        }
    }
    
    /**
     * Publier une notification de commentaire (auteur de l'article)
     */
    public void publishCommentNotification(Long articleAuteurId, String articleTitre, String commentAuteur) {
        try {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(articleAuteurId);
            request.setDescription(String.format(
                "Nouveau commentaire sur votre article '%s' par %s", 
                articleTitre, commentAuteur
            ));
            
            sendNotification(request);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification de commentaire: " + e.getMessage());
        }
    }
    
    /**
     * Publier une notification de commentaire ajouté (client)
     */
    public void publishCommentAddedNotification(Long clientId, String articleTitre) {
        try {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(clientId);
            request.setDescription(String.format(
                "Votre commentaire sur l'article '%s' a été publié avec succès!", 
                articleTitre
            ));
            
            sendNotification(request);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification: " + e.getMessage());
        }
    }
    
    /**
     * Publier une notification de mise à jour de profil
     */
    public void publishProfileUpdateNotification(Long userId, String message) {
        try {
            CreateNotificationRequest request = new CreateNotificationRequest();
            request.setUserId(userId);
            request.setDescription(message);
            
            sendNotification(request);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification de profil: " + e.getMessage());
        }
    }
    
    /**
     * Méthode générique pour envoyer une notification
     */
    private void sendNotification(CreateNotificationRequest request) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<CreateNotificationRequest> entity = new HttpEntity<>(request, headers);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(
                NOTIFICATION_SERVICE_URL, 
                entity, 
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Notification envoyée avec succès");
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de la notification: " + e.getMessage());
        }
    }
}