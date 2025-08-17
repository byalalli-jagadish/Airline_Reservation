package com.skyway.airline.controller;

import com.skyway.airline.model.Booking;
import com.skyway.airline.model.Notification;
import com.skyway.airline.model.NotificationType;
import com.skyway.airline.model.User;
import com.skyway.airline.payload.response.MessageResponse;
import com.skyway.airline.repository.BookingRepository;
import com.skyway.airline.repository.NotificationRepository;
import com.skyway.airline.repository.UserRepository;
import com.skyway.airline.security.services.UserDetailsImpl;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private JavaMailSender mailSender;

    @PostMapping("/email")
    public ResponseEntity<?> sendBookingConfirmationEmail(@RequestParam Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        User user = booking.getUser();
        String recipientEmail = booking.getContactEmail();
        
        try {
            // Create email content
            String subject = "Booking Confirmation - " + booking.getBookingReference();
            String content = createBookingConfirmationEmailContent(booking);
            
            // Send email
            sendEmail(recipientEmail, subject, content);
            
            // Create notification record
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setSubject(subject);
            notification.setContent(content);
            notification.setType(NotificationType.BOOKING_CONFIRMATION);
            notification.setBooking(booking);
            notification.setFlight(booking.getFlight());
            
            notificationRepository.save(notification);
            
            // Update booking
            booking.setEmailNotificationSent(true);
            bookingRepository.save(booking);
            
            return ResponseEntity.ok(new MessageResponse("Booking confirmation email sent successfully", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Failed to send email: " + e.getMessage(), false));
        }
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUserNotifications(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Notification> notifications = notificationRepository.findByUserOrderBySentAtDesc(user);
        
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread")
    public ResponseEntity<?> getUnreadNotifications(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Notification> notifications = notificationRepository.findByUserAndIsRead(user, false);
        
        return ResponseEntity.ok(notifications);
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<?> markNotificationAsRead(@PathVariable Long id, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Notification not found"));
        
        // Check if the notification belongs to the authenticated user
        if (!notification.getUser().getId().equals(userDetails.getId())) {
            return ResponseEntity.status(403)
                    .body(new MessageResponse("You don't have permission to access this notification", false));
        }
        
        notification.setIsRead(true);
        notificationRepository.save(notification);
        
        return ResponseEntity.ok(new MessageResponse("Notification marked as read", true));
    }

    @PostMapping("/admin/send")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> sendAdminNotification(@RequestParam Long userId, @RequestParam String subject, @RequestParam String content) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        try {
            // Send email if user has email
            if (user.getEmail() != null && !user.getEmail().isEmpty()) {
                sendEmail(user.getEmail(), subject, content);
            }
            
            // Create notification record
            Notification notification = new Notification();
            notification.setUser(user);
            notification.setSubject(subject);
            notification.setContent(content);
            notification.setType(NotificationType.GENERAL);
            
            notificationRepository.save(notification);
            
            return ResponseEntity.ok(new MessageResponse("Notification sent successfully", true));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Failed to send notification: " + e.getMessage(), false));
        }
    }

    private String createBookingConfirmationEmailContent(Booking booking) {
        StringBuilder content = new StringBuilder();
        content.append("<html><body>");
        content.append("<h1>Booking Confirmation</h1>");
        content.append("<p>Dear ").append(booking.getUser().getFullName()).append(",</p>");
        content.append("<p>Thank you for booking with SkyWay Airlines. Your booking has been confirmed.</p>");
        content.append("<h2>Booking Details</h2>");
        content.append("<p><strong>Booking Reference:</strong> ").append(booking.getBookingReference()).append("</p>");
        content.append("<p><strong>Flight Number:</strong> ").append(booking.getFlight().getFlightNumber()).append("</p>");
        content.append("<p><strong>From:</strong> ").append(booking.getFlight().getOrigin()).append("</p>");
        content.append("<p><strong>To:</strong> ").append(booking.getFlight().getDestination()).append("</p>");
        content.append("<p><strong>Departure:</strong> ").append(booking.getFlight().getDepartureTime()).append("</p>");
        content.append("<p><strong>Arrival:</strong> ").append(booking.getFlight().getArrivalTime()).append("</p>");
        content.append("<p><strong>Travel Class:</strong> ").append(booking.getTravelClass()).append("</p>");
        content.append("<p><strong>Total Price:</strong> $").append(booking.getTotalPrice()).append("</p>");
        
        content.append("<h2>Passenger Information</h2>");
        content.append("<ul>");
        booking.getPassengers().forEach(passenger -> {
            content.append("<li>").append(passenger.getFirstName()).append(" ").append(passenger.getLastName()).append("</li>");
        });
        content.append("</ul>");
        
        content.append("<p>Please arrive at the airport at least 2 hours before your scheduled departure time.</p>");
        content.append("<p>Thank you for choosing SkyWay Airlines.</p>");
        content.append("</body></html>");
        
        return content.toString();
    }

    private void sendEmail(String to, String subject, String content) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(content, true); // true indicates HTML content
        
        mailSender.send(message);
    }
}
