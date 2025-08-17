package com.skyway.airline.repository;

import com.skyway.airline.model.Flight;
import com.skyway.airline.model.FlightStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    List<Flight> findByOriginAndDestinationAndDepartureTimeBetween(
            String origin, String destination, LocalDateTime start, LocalDateTime end);
    
    List<Flight> findByStatus(FlightStatus status);
    
    @Query("SELECT f FROM Flight f WHERE f.origin = :origin AND f.destination = :destination " +
           "AND DATE(f.departureTime) = DATE(:departureDate) AND f.availableSeats > 0")
    List<Flight> searchAvailableFlights(
            @Param("origin") String origin, 
            @Param("destination") String destination, 
            @Param("departureDate") LocalDateTime departureDate);
    
    @Query("SELECT f FROM Flight f WHERE f.flightNumber = :flightNumber AND DATE(f.departureTime) = DATE(:date)")
    List<Flight> findByFlightNumberAndDate(
            @Param("flightNumber") String flightNumber, 
            @Param("date") LocalDateTime date);
}
