package com.iset.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iset.DTO.CreateNotificationRequest;  // DTO for creating notifications
import com.iset.DTO.NotificationDTO;             // DTO for returning notifications
import com.iset.entity.Notification;
import com.iset.entity.User;
import com.iset.repository.NotificationRepository;

@Service
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    
    // Create notification
    @Transactional
    public NotificationDTO createNotification(CreateNotificationRequest request) {
        try {
            // Create a lightweight User reference without full entity
            User user = new User();
            user.setId(request.getUserId());
            
            Notification notification = new Notification();
            notification.setDescription(request.getDescription());
            notification.setUserId(request.getUserId()); 
            
            Notification savedNotification = notificationRepository.save(notification);
            return convertToDTO(savedNotification);
        } catch (Exception e) {
            throw new RuntimeException("Erreur lors de la création de la notification: " + e.getMessage());
        }
    }
    
    // Get all notifications for a user
    public List<NotificationDTO> getNotificationsByUserId(Long userId) {
        return notificationRepository.findByUserIdOrderByIdDesc(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // Get notification by ID
    public NotificationDTO getNotificationById(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        return convertToDTO(notification);
    }
    
    // Delete notification
    @Transactional
    public void deleteNotification(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification non trouvée"));
        notificationRepository.delete(notification);
    }
    
    // Delete all notifications for a user
    @Transactional
    public void deleteAllNotificationsByUserId(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserId(userId);
        notificationRepository.deleteAll(notifications);
    }
    
    // Convert Notification to NotificationDTO
    private NotificationDTO convertToDTO(Notification notification) {
        NotificationDTO dto = new NotificationDTO();
        dto.setId(notification.getId());
        dto.setDescription(notification.getDescription());
        dto.setUserId(notification.getUserId());
        return dto;
    }
}