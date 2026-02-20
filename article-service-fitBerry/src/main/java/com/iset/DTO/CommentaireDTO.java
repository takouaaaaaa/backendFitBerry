package com.iset.DTO;

import java.time.LocalDateTime;

/**
 * DTO for Commentaire to avoid circular reference issues
 */
public class CommentaireDTO {
    private Long id;
    private String titre;
    private String description;
    private Long userId;
    private Long articleId;
    private LocalDateTime createdAt;
    
    // Constructors
    public CommentaireDTO() {}
    
    public CommentaireDTO(Long id, String titre, String description, Long userId, Long articleId, LocalDateTime createdAt) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.userId = userId;
        this.articleId = articleId;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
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
    
    public Long getUserId() {
        return userId;
    }
    
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    
    public Long getArticleId() {
        return articleId;
    }
    
    public void setArticleId(Long articleId) {
        this.articleId = articleId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}