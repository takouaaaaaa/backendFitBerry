package com.iset.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;


@Entity
@Table(name = "Commentaires")
public class Commentaire {
	
	 	@Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	    
	    @Column(nullable = false)
	    private String titre;
	    
	    @Column(nullable = false, columnDefinition = "TEXT")
	    private String description;
	    
	    @Column(nullable = false)
	    private Long userId; // Reference to User Service
	    
	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "article_id", nullable = false)
	    @JsonIgnoreProperties({"commentaires", "hibernateLazyInitializer", "handler"}) 
	    private Article article;
	    
		@Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
		private Boolean isDeleted = false;
		
		@Column(nullable = true)
		private LocalDateTime createdAt;
		

		public Boolean getIsDeleted() {
			return isDeleted;
		}

		public void setIsDeleted(Boolean isDeleted) {
			this.isDeleted = isDeleted;
		}

		public LocalDateTime getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}

		public LocalDateTime getDeletedAt() {
			return deletedAt;
		}

		public void setDeletedAt(LocalDateTime deletedAt) {
			this.deletedAt = deletedAt;
		}

		@Column(nullable = true)
		private LocalDateTime deletedAt;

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

		public Article getArticle() {
			return article;
		}

		public void setArticle(Article article) {
			this.article = article;
		}

		public Commentaire(Long id, String titre, String description, Long userId, Article article) {
			super();
			this.id = id;
			this.titre = titre;
			this.description = description;
			this.userId = userId;
			this.article = article;
			this.createdAt = LocalDateTime.now();
		}

		public Commentaire() {
			super();
		}
	    
	    

}
