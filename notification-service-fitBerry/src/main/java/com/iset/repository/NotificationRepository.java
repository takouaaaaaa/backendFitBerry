package com.iset.repository;

import com.iset.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
	// Find all notifications for a specific user
    List<Notification> findByUserId(Long userId);
    
    // Find notifications ordered by most recent
    List<Notification> findByUserIdOrderByIdDesc(Long userId);
}