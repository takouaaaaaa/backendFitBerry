package com.iset.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.iset.entity.User;
import com.iset.repository.UserRepository;

import java.util.*;

@Service
public class KeycloakUserSyncService {
    
    @Value("${keycloak.auth-server-url:http://localhost:8180}")
    private String keycloakServerUrl;
    
    @Value("${keycloak.realm:fitBerry-realm}")
    private String realm;
    
    @Value("${keycloak.admin.username:admin}")
    private String adminUsername;
    
    @Value("${keycloak.admin.password:admin}")
    private String adminPassword;
    
    private final UserRepository userRepository;
    private final RestTemplate restTemplate;
    
    public KeycloakUserSyncService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.restTemplate = new RestTemplate();
    }
    
    /**
     * Synchronize a user to Keycloak
     */
    public void syncUserToKeycloak(User user) {
        String accessToken = getAdminAccessToken();
        
        Map<String, Object> keycloakUser = new HashMap<>();
        keycloakUser.put("username", user.getEmail());
        keycloakUser.put("email", user.getEmail());
        keycloakUser.put("enabled", true);
        keycloakUser.put("emailVerified", true);
        keycloakUser.put("firstName", "User");
        keycloakUser.put("lastName", String.valueOf(user.getId()));
        
        // Set credentials
        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", user.getMotDePasse()); 
        credential.put("temporary", false);
        keycloakUser.put("credentials", Arrays.asList(credential));
        
        // Set roles based on user type
        keycloakUser.put("realmRoles", Arrays.asList(user.getRole().name()));
        
        // Additional attributes
        Map<String, List<String>> attributes = new HashMap<>();
        attributes.put("userId", Arrays.asList(String.valueOf(user.getId())));
        keycloakUser.put("attributes", attributes);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        
        HttpEntity<Map<String, Object>> request = new HttpEntity<>(keycloakUser, headers);
        
        String url = keycloakServerUrl + "/admin/realms/" + realm + "/users";
        
        try {
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("User synced to Keycloak: " + user.getEmail());
                
                // Assign role to user
                String userId = extractUserIdFromLocationHeader(response.getHeaders().getLocation());
                assignRoleToUser(accessToken, userId, user.getRole().name());
            }
        } catch (Exception e) {
            System.err.println("Failed to sync user to Keycloak: " + e.getMessage());
        }
    }
    
    /**
     * Get admin access token from Keycloak
     */
    private String getAdminAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        
        String body = "grant_type=password" +
                "&client_id=admin-cli" +
                "&username=" + adminUsername +
                "&password=" + adminPassword;
        
        HttpEntity<String> request = new HttpEntity<>(body, headers);
        
        String url = keycloakServerUrl + "/realms/master/protocol/openid-connect/token";
        
        ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
        return (String) response.getBody().get("access_token");
    }
    
    /**
     * Assign role to user in Keycloak
     */
    private void assignRoleToUser(String accessToken, String userId, String roleName) {
        // First, get the role ID
        String roleId = getRoleId(accessToken, roleName);
        
        if (roleId == null) {
            System.err.println("Role not found: " + roleName);
            return;
        }
        
        Map<String, Object> role = new HashMap<>();
        role.put("id", roleId);
        role.put("name", roleName);
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(accessToken);
        
        HttpEntity<List<Map<String, Object>>> request = new HttpEntity<>(Arrays.asList(role), headers);
        
        String url = keycloakServerUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/realm";
        
        restTemplate.postForEntity(url, request, String.class);
    }
    
    /**
     * Get role ID by role name
     */
    private String getRoleId(String accessToken, String roleName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        
        HttpEntity<Void> request = new HttpEntity<>(headers);
        
        String url = keycloakServerUrl + "/admin/realms/" + realm + "/roles/" + roleName;
        
        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);
            return (String) response.getBody().get("id");
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Extract user ID from Location header
     */
    private String extractUserIdFromLocationHeader(java.net.URI location) {
        if (location == null) return null;
        String path = location.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }
    
    /**
     * Sync all existing users to Keycloak (run once during migration)
     */
    public void syncAllUsers() {
        List<User> users = userRepository.findAll();
        for (User user : users) {
            syncUserToKeycloak(user);
        }
    }
}
