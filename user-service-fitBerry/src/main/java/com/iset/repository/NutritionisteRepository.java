package com.iset.repository;

import com.iset.entity.Nutritioniste;
import com.iset.projection.NutritionistProjection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface NutritionisteRepository extends JpaRepository<Nutritioniste, Long> {

    Optional<NutritionistProjection> findProjectedById(Long id);
}

