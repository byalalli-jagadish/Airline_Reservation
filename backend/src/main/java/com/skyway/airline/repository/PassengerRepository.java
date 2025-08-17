package com.skyway.airline.repository;

import com.skyway.airline.model.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassengerRepository extends JpaRepository<Passenger, Long> {
    List<Passenger> findByBookingId(Long bookingId);
    
    List<Passenger> findByLastNameAndFirstName(String lastName, String firstName);
    
    List<Passenger> findByPassportNumber(String passportNumber);
    
    // Using explicit query instead of derived method name
    @org.springframework.data.jpa.repository.Query("SELECT p FROM Passenger p WHERE p.checkedIn = :checkedIn")
    List<Passenger> findByCheckedIn(@org.springframework.data.repository.query.Param("checkedIn") Boolean checkedIn);
    
    List<Passenger> findByBookingFlightId(Long flightId);
}
