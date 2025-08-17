package com.skyway.airline.repository;

import com.skyway.airline.model.Notification;
import com.skyway.airline.model.NotificationType;
import com.skyway.airline.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUser(User user);
    
    List<Notification> findByUserAndIsRead(User user, Boolean isRead);
    
    List<Notification> findByUserAndType(User user, NotificationType type);
    
    List<Notification> findByBookingId(Long bookingId);
    
    List<Notification> findByFlightId(Long flightId);
    
    List<Notification> findBySentAtBetween(LocalDateTime start, LocalDateTime end);
    
    List<Notification> findByUserOrderBySentAtDesc(User user);
}
