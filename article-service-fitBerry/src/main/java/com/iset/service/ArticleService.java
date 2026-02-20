package com.iset.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iset.DTO.ArticleDTO;
import com.iset.DTO.CreateArticleRequest;
import com.iset.entity.Article;
import com.iset.entity.Commentaire;
import com.iset.entity.Nutritioniste;
import com.iset.entity.User;
import com.iset.repository.ArticleRepository;
import com.iset.repository.CommentaireRepository;
import com.iset.repository.UserRepository;

@Service
public class ArticleService {
    
    private final ArticleRepository articleRepository;
    private final UserRepository userRepository;
    private final CommentaireRepository commentaireRepository;
    private final FileStorageService fileStorageService;
    private final NotificationEventPublisher notificationPublisher;
    
    public ArticleService(ArticleRepository articleRepository, 
                         UserRepository userRepository,
                         CommentaireRepository commentaireRepository,
                         FileStorageService fileStorageService,
                         NotificationEventPublisher notificationPublisher) {
        this.articleRepository = articleRepository;
        this.userRepository = userRepository;
        this.commentaireRepository = commentaireRepository;
        this.fileStorageService = fileStorageService;
        this.notificationPublisher = notificationPublisher;
    }
    
    /**
     * Créer un article - AVEC NOTIFICATION
     */
    @Transactional
    public ArticleDTO createArticle(CreateArticleRequest request, Long nutritionnisteId, String email) {
        // Vérifier que l'utilisateur existe
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
        
        // Vérifier que l'email correspond au nutritionnisteId
        if (!user.getId().equals(nutritionnisteId)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à créer des articles pour cet utilisateur");
        }
        
        if (user.getRole() != User.Role.NUTRITIONNISTE) {
            throw new RuntimeException("Seul un nutritionniste peut créer un article");
        }
        
        Article article = new Article();
        article.setTitre(request.getTitre());
        article.setDescription(request.getDescription());
        article.setImageURL(request.getImageURL());
        article.setAuteurId(nutritionnisteId);
        
        Article savedArticle = articleRepository.save(article);
        
        // ✅ ENVOYER LA NOTIFICATION DE CRÉATION D'ARTICLE
        try {
            notificationPublisher.publishArticleCreationNotification(
                nutritionnisteId, 
                savedArticle.getTitre()
            );
        } catch (Exception e) {
            System.err.println("Échec de l'envoi de la notification: " + e.getMessage());
        }
        
        return convertToDTO(savedArticle);
    }
    
    /**
     * Mettre à jour un article
     */
    @Transactional
    public ArticleDTO updateArticle(Long articleId, CreateArticleRequest request, Long nutritionnisteId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
        
        if (!user.getId().equals(nutritionnisteId)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à modifier des articles pour cet utilisateur");
        }
        
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        
        if (!article.getAuteurId().equals(nutritionnisteId)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à modifier cet article");
        }
        
        article.setTitre(request.getTitre());
        article.setDescription(request.getDescription());
        article.setImageURL(request.getImageURL());
        
        Article updatedArticle = articleRepository.save(article);
        return convertToDTO(updatedArticle);
    }
    
    /**
     * Supprimer un article
     */
    @Transactional
    public void deleteArticle(Long articleId, Long nutritionnisteId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
        
        if (!user.getId().equals(nutritionnisteId)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à supprimer des articles pour cet utilisateur");
        }
        
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        
        if (!article.getAuteurId().equals(nutritionnisteId)) {
            throw new RuntimeException("Vous n'êtes pas autorisé à supprimer cet article");
        }
        
        article.setIsDeleted(true);
        article.setDeletedAt(java.time.LocalDateTime.now());
        articleRepository.save(article);
    }
    
    public List<ArticleDTO> getAllArticles() {
        return articleRepository.findAll().stream()
                .filter(article -> !article.getIsDeleted())
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public ArticleDTO getArticleById(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        
        if (article.getIsDeleted()) {
            throw new RuntimeException("Article non trouvé");
        }
        
        return convertToDTO(article);
    }
    
    public List<ArticleDTO> getArticlesByNutritionniste(Long nutritionnisteId) {
        return articleRepository.findByAuteurId(nutritionnisteId).stream()
                .filter(article -> !article.getIsDeleted())
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Ajouter un commentaire - AVEC NOTIFICATIONS
     */
    @Transactional
    public Commentaire addComment(Long articleId, String email, Map<String, String> request) {
        // Obtenir l'utilisateur par email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
        
        // Vérifier que l'article existe
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        
        // Créer le nouveau commentaire
        Commentaire commentaire = new Commentaire();
        commentaire.setTitre(request.get("titre"));
        commentaire.setDescription(request.get("description"));
        commentaire.setUserId(user.getId());
        commentaire.setArticle(article);
        commentaire.setCreatedAt(java.time.LocalDateTime.now());
        
        Commentaire savedCommentaire = commentaireRepository.save(commentaire);
        
        // ✅ ENVOYER NOTIFICATION À L'AUTEUR DE L'ARTICLE
        try {
            User articleAuteur = userRepository.findById(article.getAuteurId()).orElse(null);
            if (articleAuteur != null) {
                notificationPublisher.publishCommentNotification(
                    article.getAuteurId(), 
                    article.getTitre(), 
                    user.getEmail()
                );
            }
        } catch (Exception e) {
            System.err.println("Échec de l'envoi de la notification à l'auteur: " + e.getMessage());
        }
        
        // ✅ ENVOYER NOTIFICATION AU CLIENT QUI A COMMENTÉ
        try {
            notificationPublisher.publishCommentAddedNotification(
                user.getId(), 
                article.getTitre()
            );
        } catch (Exception e) {
            System.err.println("Échec de l'envoi de la notification au client: " + e.getMessage());
        }
        
        return savedCommentaire;
    }
    
    /**
     * Supprimer un commentaire
     */
    @Transactional
    public void deleteComment(Long commentaireId, String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'email: " + email));
        
        Commentaire commentaire = commentaireRepository.findById(commentaireId)
                .orElseThrow(() -> new RuntimeException("Commentaire non trouvé"));
        
        if (!commentaire.getUserId().equals(user.getId())) {
            throw new RuntimeException("Vous n'êtes pas autorisé à supprimer ce commentaire");
        }
        
        commentaire.setIsDeleted(true);
        commentaire.setDeletedAt(java.time.LocalDateTime.now());
        commentaireRepository.save(commentaire);
    }
    
    private ArticleDTO convertToDTO(Article article) {
        try {
            User user = userRepository.findById(article.getAuteurId())
                    .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
            
            Nutritioniste nutritioniste = null;
            if (user instanceof Nutritioniste) {
                nutritioniste = (Nutritioniste) user;
            }
            
            return convertToDTO(article, user, nutritioniste);
        } catch (Exception ex) {
            return convertToDTO(article, null, null);
        }
    }
    
    private ArticleDTO convertToDTO(Article article, User user, Nutritioniste nutritioniste) {
        ArticleDTO dto = new ArticleDTO();
        dto.setId(article.getId());
        dto.setTitre(article.getTitre());
        dto.setDescription(article.getDescription());
        dto.setImageURL(article.getImageURL());
        dto.setAuteurId(article.getAuteurId());
        
        if (user != null) {
            dto.setAuteurEmail(user.getEmail());
        }
        
        if (nutritioniste != null) {
            dto.setAuteurNom(nutritioniste.getNom());
            dto.setAuteurPrenom(nutritioniste.getPrenom());
        }
        
        return dto;
    }
    
    // Méthodes admin
    public List<ArticleDTO> getAllArticlesForAdmin() {
        return articleRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public void adminDeleteArticle(Long articleId) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        
        articleRepository.delete(article);
    }
    
    @Transactional
    public ArticleDTO adminUpdateArticle(Long articleId, CreateArticleRequest request) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("Article non trouvé"));
        
        article.setTitre(request.getTitre());
        article.setDescription(request.getDescription());
        article.setImageURL(request.getImageURL());
        
        Article updatedArticle = articleRepository.save(article);
        return convertToDTO(updatedArticle);
    }
}