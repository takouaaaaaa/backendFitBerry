package com.iset.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.iset.DTO.ArticleDTO;
import com.iset.DTO.CommentaireDTO;
import com.iset.DTO.CreateArticleRequest;
import com.iset.entity.Article;
import com.iset.entity.Commentaire;
import com.iset.repository.ArticleRepository;
import com.iset.repository.CommentaireRepository;
import com.iset.service.ArticleService;
import com.iset.service.FileStorageService;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    private final ArticleService articleService;
    private final FileStorageService fileStorageService;
    private final ArticleRepository articleRepository;
    private final CommentaireRepository commentaireRepository;

    public ArticleController(ArticleService articleService, FileStorageService fileStorageService,
                            ArticleRepository articleRepository, CommentaireRepository commentaireRepository) {
        this.articleService = articleService;
        this.fileStorageService = fileStorageService;
        this.articleRepository = articleRepository;
        this.commentaireRepository = commentaireRepository;
    }

    // ============ ARTICLE ENDPOINTS ============

    @PostMapping("/nutritionniste/{nutritionnisteId}")
    @PreAuthorize("hasRole('NUTRITIONNISTE')")
    public ResponseEntity<?> createArticle(
            @RequestBody CreateArticleRequest request,
            @PathVariable Long nutritionnisteId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            ArticleDTO article = articleService.createArticle(request, nutritionnisteId, email);
            return ResponseEntity.ok(article);
        } catch (RuntimeException e) {
            System.err.println("Error creating article: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ArticleErrorResponse(e.getMessage()));
        }
    }

    @PutMapping("/{articleId}/nutritionniste/{nutritionnisteId}")
    @PreAuthorize("hasRole('NUTRITIONNISTE')")
    public ResponseEntity<?> updateArticle(
            @PathVariable Long articleId,
            @RequestBody CreateArticleRequest request,
            @PathVariable Long nutritionnisteId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            ArticleDTO article = articleService.updateArticle(articleId, request, nutritionnisteId, email);
            return ResponseEntity.ok(article);
        } catch (RuntimeException e) {
            System.err.println("Error updating article: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ArticleErrorResponse(e.getMessage()));
        }
    }

    @DeleteMapping("/{articleId}/nutritionniste/{nutritionnisteId}")
    @PreAuthorize("hasRole('NUTRITIONNISTE')")
    public ResponseEntity<?> deleteArticle(
            @PathVariable Long articleId,
            @PathVariable Long nutritionnisteId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            articleService.deleteArticle(articleId, nutritionnisteId, email);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            System.err.println("Error deleting article: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ArticleErrorResponse(e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<List<ArticleDTO>> getAllArticles() {
        List<ArticleDTO> articles = articleService.getAllArticles();
        return ResponseEntity.ok(articles);
    }

    @GetMapping("/{articleId}")
    public ResponseEntity<ArticleDTO> getArticleById(@PathVariable Long articleId) {
        try {
            ArticleDTO article = articleService.getArticleById(articleId);
            return ResponseEntity.ok(article);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/nutritionniste/{nutritionnisteId}")
    public ResponseEntity<List<ArticleDTO>> getArticlesByNutritionniste(
            @PathVariable Long nutritionnisteId) {
        List<ArticleDTO> articles = articleService.getArticlesByNutritionniste(nutritionnisteId);
        return ResponseEntity.ok(articles);
    }

    @PostMapping("/upload-image")
    @PreAuthorize("hasRole('NUTRITIONNISTE')")
    public ResponseEntity<?> uploadImage(@RequestParam("image") MultipartFile file) {
        try {
            String imageUrl = fileStorageService.storeFile(file);
            Map<String, String> response = new HashMap<>();
            response.put("imageUrl", imageUrl);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Upload failed: " + ex.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    // ============ COMMENTS ENDPOINTS - ⭐ FIXED TO RETURN DTO ============

    /**
     * Add comment to article - Returns DTO to avoid circular reference
     */
    @PostMapping("/{articleId}/commentaires")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> addCommentaire(
            @PathVariable Long articleId,
            @RequestBody Map<String, String> request,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                throw new RuntimeException("Email not found in token");
            }

            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("Article not found"));

            if (!request.containsKey("titre") || request.get("titre").isEmpty()) {
                throw new RuntimeException("Titre is required");
            }
            if (!request.containsKey("description") || request.get("description").isEmpty()) {
                throw new RuntimeException("Description is required");
            }

            Commentaire savedCommentaire = articleService.addComment(articleId, email, request);

            // ⭐ Return DTO instead of entity to avoid circular reference
            CommentaireDTO response = new CommentaireDTO(
                savedCommentaire.getId(),
                savedCommentaire.getTitre(),
                savedCommentaire.getDescription(),
                savedCommentaire.getUserId(),
                savedCommentaire.getArticle().getId(),
                savedCommentaire.getCreatedAt()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception ex) {
            System.err.println("Error adding comment: " + ex.getMessage());
            return ResponseEntity.badRequest()
                    .body(new ArticleErrorResponse(ex.getMessage()));
        }
    }

    /**
     * Get all comments for an article - ⭐ Returns DTOs to avoid circular reference
     */
    @GetMapping("/{articleId}/commentaires")
    public ResponseEntity<List<CommentaireDTO>> getArticleCommentaires(@PathVariable Long articleId) {
        try {
            Article article = articleRepository.findById(articleId)
                    .orElseThrow(() -> new RuntimeException("Article not found"));

            List<Commentaire> commentaires = commentaireRepository.findByArticleIdAndIsDeletedFalse(articleId);
            
            // ⭐ Convert to DTOs to avoid circular reference
            List<CommentaireDTO> commentaireDTOs = commentaires.stream()
                .map(c -> new CommentaireDTO(
                    c.getId(),
                    c.getTitre(),
                    c.getDescription(),
                    c.getUserId(),
                    c.getArticle().getId(),
                    c.getCreatedAt()
                ))
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(commentaireDTOs);
        } catch (Exception ex) {
            System.err.println("Error fetching comments: " + ex.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/commentaires/{commentaireId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> deleteCommentaire(
            @PathVariable Long commentaireId,
            @AuthenticationPrincipal Jwt jwt) {
        try {
            String email = jwt.getClaim("email");
            if (email == null) {
                email = jwt.getClaim("preferred_username");
            }
            
            if (email == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            articleService.deleteComment(commentaireId, email);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ArticleErrorResponse(e.getMessage()));
        }
    }

    // ============ ADMIN ENDPOINTS ============

    @GetMapping("/admin/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ArticleDTO>> getAllArticlesForAdmin() {
        try {
            List<ArticleDTO> articles = articleService.getAllArticlesForAdmin();
            return ResponseEntity.ok(articles);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/admin/{articleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> adminDeleteArticle(@PathVariable Long articleId) {
        try {
            articleService.adminDeleteArticle(articleId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PutMapping("/admin/{articleId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ArticleDTO> adminUpdateArticle(
            @PathVariable Long articleId,
            @RequestBody CreateArticleRequest request) {
        try {
            ArticleDTO article = articleService.adminUpdateArticle(articleId, request);
            return ResponseEntity.ok(article);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/admin/commentaires")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CommentaireDTO>> getAllCommentaires() {
        try {
            List<Commentaire> commentaires = commentaireRepository.findAll();
            List<CommentaireDTO> dtos = commentaires.stream()
                .map(c -> new CommentaireDTO(
                    c.getId(),
                    c.getTitre(),
                    c.getDescription(),
                    c.getUserId(),
                    c.getArticle() != null ? c.getArticle().getId() : null,
                    c.getCreatedAt()
                ))
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @DeleteMapping("/admin/commentaires/{commentaireId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> adminDeleteCommentaire(@PathVariable Long commentaireId) {
        try {
            Commentaire commentaire = commentaireRepository.findById(commentaireId)
                    .orElseThrow(() -> new RuntimeException("Commentaire not found"));

            commentaireRepository.delete(commentaire);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/admin/{articleId}/commentaires")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<CommentaireDTO>> getArticleCommentairesForAdmin(@PathVariable Long articleId) {
        try {
            List<Commentaire> commentaires = commentaireRepository.findByArticleId(articleId);
            List<CommentaireDTO> dtos = commentaires.stream()
                .map(c -> new CommentaireDTO(
                    c.getId(),
                    c.getTitre(),
                    c.getDescription(),
                    c.getUserId(),
                    c.getArticle().getId(),
                    c.getCreatedAt()
                ))
                .collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    static class ArticleErrorResponse {
        private String error;
        
        public ArticleErrorResponse(String error) {
            this.error = error;
        }
        
        public String getError() {
            return error;
        }
        
        public void setError(String error) {
            this.error = error;
        }
    }
}