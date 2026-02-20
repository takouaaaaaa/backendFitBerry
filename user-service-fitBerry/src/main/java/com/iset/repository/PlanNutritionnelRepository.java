package com.iset.repository;

import com.iset.entity.PlanNutritionnel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PlanNutritionnelRepository extends JpaRepository<PlanNutritionnel, Long> {
    
    List<PlanNutritionnel> findByClientIdAndIsDeletedFalseOrderByCreatedAtDesc(Long clientId);
    
    List<PlanNutritionnel> findByClientIdOrderByCreatedAtDesc(Long clientId);
}