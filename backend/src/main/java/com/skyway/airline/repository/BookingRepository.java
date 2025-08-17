package com.skyway.airline.repository;

import com.skyway.airline.model.Booking;
import com.skyway.airline.model.BookingStatus;
import com.skyway.airline.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByUser(User user);
    
    List<Booking> findByUserAndStatus(User user, BookingStatus status);
    
    Optional<Booking> findByBookingReference(String bookingReference);
    
    List<Booking> findByFlightId(Long flightId);
    
    List<Booking> findByBookingDateBetween(LocalDateTime start, LocalDateTime end);
    
    List<Booking> findByStatus(BookingStatus status);
    
    List<Booking> findByUserAndFlightDepartureTimeBetween(User user, LocalDateTime start, LocalDateTime end);
}
