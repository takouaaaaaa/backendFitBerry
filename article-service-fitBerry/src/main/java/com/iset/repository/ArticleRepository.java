package com.iset.repository;

import com.iset.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

	    // Trouver tous les articles d'un nutritionniste par son ID
	    List<Article> findByAuteurId(Long auteurId);
	   
	
}