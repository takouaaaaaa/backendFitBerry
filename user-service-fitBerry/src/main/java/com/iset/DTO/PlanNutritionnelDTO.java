package com.iset.DTO;

import java.time.LocalDateTime;

public class PlanNutritionnelDTO {
    
    private Long id;
    private Long clientId;
    private String titre;
    private String description;
    private String recommendations;
    private Integer calories;
    private Integer proteins;
    private Integer carbs;
    private Integer fats;
    private LocalDateTime createdAt;

    public PlanNutritionnelDTO() {}

    public PlanNutritionnelDTO(Long id, Long clientId, String titre, String description, 
                              String recommendations, Integer calories, Integer proteins, 
                              Integer carbs, Integer fats, LocalDateTime createdAt) {
        this.id = id;
        this.clientId = clientId;
        this.titre = titre;
        this.description = description;
        this.recommendations = recommendations;
        this.calories = calories;
        this.proteins = proteins;
        this.carbs = carbs;
        this.fats = fats;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getClientId() {
        return clientId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRecommendations() {
        return recommendations;
    }

    public void setRecommendations(String recommendations) {
        this.recommendations = recommendations;
    }

    public Integer getCalories() {
        return calories;
    }

    public void setCalories(Integer calories) {
        this.calories = calories;
    }

    public Integer getProteins() {
        return proteins;
    }

    public void setProteins(Integer proteins) {
        this.proteins = proteins;
    }

    public Integer getCarbs() {
        return carbs;
    }

    public void setCarbs(Integer carbs) {
        this.carbs = carbs;
    }

    public Integer getFats() {
        return fats;
    }

    public void setFats(Integer fats) {
        this.fats = fats;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}