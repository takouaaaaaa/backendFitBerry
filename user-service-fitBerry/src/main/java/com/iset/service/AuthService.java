package com.iset.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.HttpClientErrorException;

import com.iset.DTO.LoginRequest;
import com.iset.DTO.LoginResponse;
import com.iset.DTO.RegisterRequest;
import com.iset.DTO.UserDTO;
import com.iset.entity.Admin;
import com.iset.entity.Client;
import com.iset.entity.Nutritioniste;
import com.iset.entity.User;
import com.iset.repository.UserRepository;

import java.util.*;

@Service
public class AuthService {
    
    @Value("${keycloak.auth-server-url:http://localhost:8180}")
    private String keycloakServerUrl;
    
    @Value("${keycloak.realm:fitBerry-realm}")
    private String realm;
    
    @Value("${keycloak.client-id:fitberry-client}")
    private String clientId;
    
    @Value("${keycloak.client-secret:}")
    private String clientSecret;
    
    private final UserRepository userRepository;
    private final KeycloakUserSyncService keycloakSyncService;
    private final NotificationEventPublisher notificationPublisher;
    private final RestTemplate restTemplate;
    
    public AuthService(UserRepository userRepository, 
                      KeycloakUserSyncService keycloakSyncService,
                      NotificationEventPublisher notificationPublisher) {
        this.userRepository = userRepository;
        this.keycloakSyncService = keycloakSyncService;
        this.notificationPublisher = notificationPublisher;
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * Register a new user - AVEC NOTIFICATIONS
     */
    @Transactional
    public UserDTO register(RegisterRequest request) {
        // Vérifier si l'utilisateur existe déjà
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé");
        }
        
        // Créer l'utilisateur selon le rôle
        User user;
        switch (request.getRole()) {
            case CLIENT:
                Client client = new Client();
                client.setEmail(request.getEmail());
                client.setMotDePasse(request.getMotDePasse());
                client.setRole(User.Role.CLIENT);
                user = client;
                break;
                
            case NUTRITIONNISTE:
                Nutritioniste nutritioniste = new Nutritioniste();
                nutritioniste.setEmail(request.getEmail());
                nutritioniste.setMotDePasse(request.getMotDePasse());
                nutritioniste.setRole(User.Role.NUTRITIONNISTE);
                nutritioniste.setNom(request.getNom());
                nutritioniste.setPrenom(request.getPrenom());
                user = nutritioniste;
                break;
                
            case ADMIN:
                Admin admin = new Admin();
                admin.setEmail(request.getEmail());
                admin.setMotDePasse(request.getMotDePasse());
                admin.setRole(User.Role.ADMIN);
                user = admin;
                break;
                
            default:
                throw new RuntimeException("Rôle invalide");
        }
        
        // Sauvegarder dans la base de données
        User savedUser = userRepository.save(user);
        
        // Synchroniser avec Keycloak
        try {
            keycloakSyncService.syncUserToKeycloak(savedUser);
        } catch (Exception e) {
            System.err.println("Échec de la synchronisation avec Keycloak: " + e.getMessage());
        }
        
        // ✅ ENVOYER LA NOTIFICATION D'INSCRIPTION
        try {
            notificationPublisher.publishUserRegistrationNotification(
                savedUser.getId(), 
                savedUser.getEmail(), 
                savedUser.getRole().name()
            );
        } catch (Exception e) {
            System.err.println("Échec de l'envoi de la notification: " + e.getMessage());
        }
        
        return convertToDTO(savedUser);
    }
    
    /**
     * Login user - AVEC NOTIFICATIONS
     */
    public LoginResponse login(LoginRequest request) {
        // Vérifier que l'utilisateur existe
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Email ou mot de passe incorrect"));
        
        // Obtenir le token depuis Keycloak
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "password");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("username", request.getEmail());
        body.add("password", request.getMotDePasse());
        
        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(body, headers);
        
        String url = keycloakServerUrl + "/realms/" + realm + "/protocol/openid-connect/token";
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);
            Map<String, Object> tokenResponse = response.getBody();
            
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setAccessToken((String) tokenResponse.get("access_token"));
            loginResponse.setRefreshToken((String) tokenResponse.get("refresh_token"));
            loginResponse.setExpiresIn((Integer) tokenResponse.get("expires_in"));
            loginResponse.setTokenType((String) tokenResponse.get("token_type"));
            loginResponse.setUser(convertToDTO(user));
            
            // ✅ ENVOYER LA NOTIFICATION DE CONNEXION
            try {
                notificationPublisher.publishUserLoginNotification(user.getId(), user.getEmail());
            } catch (Exception e) {
                System.err.println("Échec de l'envoi de la notification de connexion: " + e.getMessage());
            }
            
            return loginResponse;
        } catch (Exception e) {
            throw new RuntimeException("Authentification échouée: " + e.getMessage());
        }
    }
    
    /**
     * Logout user
     */
    public void logout(String refreshToken) {
        if (refreshToken == null || refreshToken.isEmpty()) {
            throw new RuntimeException("Refresh token est requis pour la déconnexion");
        }
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("refresh_token", refreshToken);
        
        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(body, headers);
        
        String url = keycloakServerUrl + "/realms/" + realm + "/protocol/openid-connect/logout";
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, requestEntity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Déconnexion réussie");
            }
        } catch (HttpClientErrorException e) {
            System.err.println("Échec de la déconnexion - Statut: " + e.getStatusCode());
            throw new RuntimeException("Logout échoué: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            throw new RuntimeException("Logout échoué: " + e.getMessage());
        }
    }
    
    /**
     * Refresh access token
     */
    public LoginResponse refreshToken(String refreshToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "refresh_token");
        body.add("client_id", clientId);
        body.add("client_secret", clientSecret);
        body.add("refresh_token", refreshToken);
        
        HttpEntity<MultiValueMap<String, String>> requestEntity = new HttpEntity<>(body, headers);
        
        String url = keycloakServerUrl + "/realms/" + realm + "/protocol/openid-connect/token";
        
        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);
            Map<String, Object> tokenResponse = response.getBody();
            
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setAccessToken((String) tokenResponse.get("access_token"));
            loginResponse.setRefreshToken((String) tokenResponse.get("refresh_token"));
            loginResponse.setExpiresIn((Integer) tokenResponse.get("expires_in"));
            loginResponse.setTokenType((String) tokenResponse.get("token_type"));
            
            return loginResponse;
        } catch (Exception e) {
            throw new RuntimeException("Token refresh échoué: " + e.getMessage());
        }
    }
    
    /**
     * Convert User entity to DTO
     */
    private UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole().name());
        
        if (user instanceof Nutritioniste) {
            Nutritioniste nutritioniste = (Nutritioniste) user;
            dto.setNom(nutritioniste.getNom());
            dto.setPrenom(nutritioniste.getPrenom());
        } else if (user instanceof Client) {
            Client client = (Client) user;
            dto.setAge(client.getAge());
            dto.setSexe(client.getSexe());
            dto.setPoids(client.getPoids());
            dto.setTaille(client.getTaille());
        }
        
        return dto;
    }
}