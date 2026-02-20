package com.iset.repository;

import com.iset.entity.Commentaire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CommentaireRepository extends JpaRepository<Commentaire, Long> {
	// Find all non-deleted comments for an article
		List<Commentaire> findByArticleIdAndIsDeletedFalse(Long articleId);
		
		// Find all comments (including deleted) for an article
		List<Commentaire> findByArticleId(Long articleId);
		
		// Find all comments for a user
		List<Commentaire> findByUserId(Long userId);
		
		// Find all comments for a user that aren't deleted
		List<Commentaire> findByUserIdAndIsDeletedFalse(Long userId);

}