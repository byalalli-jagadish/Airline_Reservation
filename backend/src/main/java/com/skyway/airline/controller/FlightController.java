package com.skyway.airline.controller;

import com.skyway.airline.model.Flight;
import com.skyway.airline.payload.response.FlightResponse;
import com.skyway.airline.payload.response.MessageResponse;
import com.skyway.airline.repository.FlightRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/flights")
public class FlightController {
    @Autowired
    private FlightRepository flightRepository;

    @GetMapping("/search")
    public ResponseEntity<?> searchFlights(
            @RequestParam String origin,
            @RequestParam String destination,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        List<Flight> flights = flightRepository.findByOriginAndDestinationAndDepartureTimeBetween(
                origin, destination, startOfDay, endOfDay);
        
        if (flights.isEmpty()) {
            return ResponseEntity.ok(
                    new MessageResponse("No flights found for the specified criteria", true));
        }
        
        List<FlightResponse> flightResponses = flights.stream()
                .map(this::convertToFlightResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(flightResponses);
    }

    @GetMapping("/{id}/availability")
    public ResponseEntity<?> checkSeatAvailability(@PathVariable Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        FlightResponse flightResponse = convertToFlightResponse(flight);
        
        return ResponseEntity.ok(flightResponse);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getFlightById(@PathVariable Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        FlightResponse flightResponse = convertToFlightResponse(flight);
        
        return ResponseEntity.ok(flightResponse);
    }
    
    @GetMapping("/{id}/status")
    public ResponseEntity<?> getFlightStatus(@PathVariable Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        return ResponseEntity.ok(flight.getStatus());
    }
    
    private FlightResponse convertToFlightResponse(Flight flight) {
        FlightResponse response = new FlightResponse();
        response.setId(flight.getId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setOrigin(flight.getOrigin());
        response.setDestination(flight.getDestination());
        response.setDepartureTime(flight.getDepartureTime());
        response.setArrivalTime(flight.getArrivalTime());
        response.setAvailableSeats(flight.getAvailableSeats());
        response.setEconomyPrice(flight.getEconomyPrice());
        response.setBusinessPrice(flight.getBusinessPrice());
        response.setFirstClassPrice(flight.getFirstClassPrice());
        response.setStatus(flight.getStatus());
        response.setAircraft(flight.getAircraft());
        response.setTerminal(flight.getTerminal());
        response.setGate(flight.getGate());
        
        // Calculate duration in minutes
        long durationMinutes = java.time.Duration.between(
                flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
        response.setDurationMinutes(durationMinutes);
        
        return response;
    }
}

