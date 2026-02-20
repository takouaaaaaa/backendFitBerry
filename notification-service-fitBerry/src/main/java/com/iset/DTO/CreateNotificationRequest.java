package com.iset.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateNotificationRequest {
    
    @NotNull(message = "User ID est requis")
    private Long userId;
    
    @NotBlank(message = "Description est requise")
    private String description;
    
    // Constructeurs
    public CreateNotificationRequest() {
    }
    
    public CreateNotificationRequest(Long userId, String description) {
        this.userId = userId;
        this.description = description;
    }
    
    // Getters et Setters
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}