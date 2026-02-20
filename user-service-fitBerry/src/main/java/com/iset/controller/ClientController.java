package com.iset.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.iset.DTO.ClientProfileDTO;
import com.iset.DTO.UpdateClientProfileRequest;
import com.iset.service.ClientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    
    private final ClientService clientService;
    
    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }
    
    /**
     * Update client profile - Only accessible by CLIENT role
     */
    @PutMapping("/{clientId}/profile")
    @PreAuthorize("hasRole('CLIENT') and #clientId == principal.claims['userId']")
    public ResponseEntity<ClientProfileDTO> updateProfile(
            @PathVariable Long clientId,
            @Valid @RequestBody UpdateClientProfileRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            // Verify the user is updating their own profile
            String userIdFromToken = jwt.getClaim("userId");
            if (!String.valueOf(clientId).equals(userIdFromToken)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
            
            ClientProfileDTO profile = clientService.updateClientProfile(clientId, request);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Get client profile - Accessible by CLIENT (own profile) or ADMIN/NUTRITIONNISTE
     */
    @GetMapping("/{clientId}/profile")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN', 'NUTRITIONNISTE')")
    public ResponseEntity<ClientProfileDTO> getProfile(
            @PathVariable Long clientId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            // If user is CLIENT, they can only access their own profile
            if (jwt.getClaim("realm_access") != null) {
                Map<String, Object> realmAccess = jwt.getClaim("realm_access");
                List<String> roles = (List<String>) realmAccess.get("roles");
                
                if (roles.contains("CLIENT")) {
                    String userIdFromToken = jwt.getClaim("userId");
                    if (!String.valueOf(clientId).equals(userIdFromToken)) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
                    }
                }
            }
            
            ClientProfileDTO profile = clientService.getClientProfile(clientId);
            return ResponseEntity.ok(profile);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/me/profile")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientProfileDTO> getMyProfile(@AuthenticationPrincipal Jwt jwt) {
        try {
            System.out.println("=== GET MY PROFILE ===");
            System.out.println("JWT Claims: " + jwt.getClaims());
            
            // Try to get userId from custom claim first
            String userIdFromToken = jwt.getClaim("userId");
            System.out.println("userId from claim: " + userIdFromToken);
            
            // If not found, try from attributes
            if (userIdFromToken == null) {
                Map<String, Object> attributes = jwt.getClaim("attributes");
                System.out.println("attributes: " + attributes);
                if (attributes != null && attributes.containsKey("userId")) {
                    List<String> userIds = (List<String>) attributes.get("userId");
                    userIdFromToken = userIds.get(0);
                    System.out.println("userId from attributes: " + userIdFromToken);
                }
            }
            
            // If still not found, use email
            if (userIdFromToken == null) {
                String email = jwt.getClaimAsString("email");
                System.out.println("Using email instead: " + email);
                ClientProfileDTO profile = clientService.getClientProfileByEmail(email);
                return ResponseEntity.ok(profile);
            }
            
            Long clientId = Long.parseLong(userIdFromToken);
            System.out.println("Final clientId: " + clientId);
            ClientProfileDTO profile = clientService.getClientProfile(clientId);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            System.err.println("ERROR in getMyProfile: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        
        
    }
    @PutMapping("/me/profile")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<ClientProfileDTO> updateMyProfile(
            @Valid @RequestBody UpdateClientProfileRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            System.out.println("=== UPDATE MY PROFILE ===");
            
            String userIdFromToken = jwt.getClaim("userId");
            
            if (userIdFromToken == null) {
                String email = jwt.getClaimAsString("email");
                ClientProfileDTO profile = clientService.updateClientProfileByEmail(email, request);
                return ResponseEntity.ok(profile);
            }
            
            Long clientId = Long.parseLong(userIdFromToken);
            ClientProfileDTO profile = clientService.updateClientProfile(clientId, request);
            return ResponseEntity.ok(profile);
        } catch (Exception e) {
            System.err.println("ERROR in updateMyProfile: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}