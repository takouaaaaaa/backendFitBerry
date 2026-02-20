package com.iset.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.iset.entity.User;
import com.iset.projection.ClientProjection;
import com.iset.projection.NutritionistProjection;
import com.iset.projection.UserProjection;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User>findById(Long clientId);
    Boolean existsByEmail(String email);
    List<User> findByRole(User.Role role);
 
    
    // Find user with basic projection
     Optional<UserProjection> findProjectionById(Long id);
     // Find all users with basic projection
     List<UserProjection> findAllProjectedBy();

    
}
