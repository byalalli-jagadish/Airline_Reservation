package com.skyway.airline.controller;

import com.skyway.airline.model.*;
import com.skyway.airline.payload.response.*;
import com.skyway.airline.repository.*;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;


@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    @Autowired
    private FlightRepository flightRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private PassengerRepository passengerRepository;

    @PostMapping("/flights")
    public ResponseEntity<?> addFlight(@Valid @RequestBody Flight flight) {
        // Validate flight data
        System.out.println("flight data--------------------"+ flight.getTotalSeats());
        if (flight.getDepartureTime().isAfter(flight.getArrivalTime())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Departure time cannot be after arrival time", false));
        }

        // Set default values if not provided
        if (flight.getStatus() == null) {
            flight.setStatus(FlightStatus.SCHEDULED);
        }
        
        flight.setTotalSeats(flight.getTotalSeats());
        if (flight.getAvailableSeats() == null) {
            flight.setAvailableSeats(flight.getTotalSeats());
        }

        // Generate flight number if not provided
        if (flight.getFlightNumber() == null || flight.getFlightNumber().isEmpty()) {
            flight.setFlightNumber(generateFlightNumber(flight.getOrigin(), flight.getDestination()));
        }

        Flight savedFlight = flightRepository.save(flight);
        
        return ResponseEntity.ok(convertToFlightResponse(savedFlight));
    }

    @PutMapping("/flights/{id}")
    public ResponseEntity<?> updateFlight(@PathVariable Long id, @Valid @RequestBody Flight flightDetails) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        // Update flight details
        flight.setOrigin(flightDetails.getOrigin());
        flight.setDestination(flightDetails.getDestination());
        flight.setDepartureTime(flightDetails.getDepartureTime());
        flight.setArrivalTime(flightDetails.getArrivalTime());
        flight.setStatus(flightDetails.getStatus());
        flight.setAircraft(flightDetails.getAircraft());
        flight.setTerminal(flightDetails.getTerminal());
        flight.setGate(flightDetails.getGate());
        flight.setEconomyPrice(flightDetails.getEconomyPrice());
        flight.setBusinessPrice(flightDetails.getBusinessPrice());
        flight.setFirstClassPrice(flightDetails.getFirstClassPrice());
        
        Flight updatedFlight = flightRepository.save(flight);
        
        return ResponseEntity.ok(convertToFlightResponse(updatedFlight));
    }

    @PutMapping("/flights/{id}/inventory")
    public ResponseEntity<?> updateSeatInventory(@PathVariable Long id, @RequestParam Integer totalSeats, @RequestParam Integer availableSeats) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        // Validate seat numbers
        if (totalSeats < availableSeats) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Total seats cannot be less than available seats", false));
        }
        
        flight.setTotalSeats(totalSeats);
        flight.setAvailableSeats(availableSeats);
        
        Flight updatedFlight = flightRepository.save(flight);
        
        return ResponseEntity.ok(convertToFlightResponse(updatedFlight));
    }

    @PutMapping("/flights/{id}/status")
    public ResponseEntity<?> updateFlightStatus(@PathVariable Long id, @RequestParam FlightStatus status) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        flight.setStatus(status);
        
        Flight updatedFlight = flightRepository.save(flight);
        
        return ResponseEntity.ok(convertToFlightResponse(updatedFlight));
    }

    @DeleteMapping("/flights/{id}")
    public ResponseEntity<?> deleteFlight(@PathVariable Long id) {
        Flight flight = flightRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Flight not found with id: " + id));
        
        // Check if flight has any bookings
        if (!flight.getBookings().isEmpty()) {
            // Instead of deleting, mark as cancelled
            flight.setStatus(FlightStatus.CANCELLED);
            flightRepository.save(flight);
            return ResponseEntity.ok(new MessageResponse("Flight has bookings and cannot be deleted. Status changed to CANCELLED.", true));
        }
        
        flightRepository.delete(flight);
        
        return ResponseEntity.ok(new MessageResponse("Flight deleted successfully", true));
    }

    @GetMapping("/flights")
    public ResponseEntity<?> getAllFlights() {
        List<Flight> flights = flightRepository.findAll();
        
        List<FlightResponse> flightResponses = flights.stream()
                .map(this::convertToFlightResponse)
                .collect(Collectors.toList());

    flightResponses.forEach(flight -> 
    System.out.println("Flight Number: " + flight.getFlightNumber() +
                       ", total seats: " + flight.getTotalSeats()));
        
        return ResponseEntity.ok(flightResponses);
    }

    @GetMapping("/flights/status/{status}")
    public ResponseEntity<?> getFlightsByStatus(@PathVariable FlightStatus status) {
        List<Flight> flights = flightRepository.findByStatus(status);
        
        List<FlightResponse> flightResponses = flights.stream()
                .map(this::convertToFlightResponse)
                .collect(Collectors.toList());
        
        return ResponseEntity.ok(flightResponses);
    }
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/bookings")
    public ResponseEntity<?> getAllBookings() {
        List<Booking> bookings = bookingRepository.findAll();
        List<BookingResponse> responses = new ArrayList<>();
        
        for (Booking booking : bookings) {
            List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
            responses.add(convertToBookingResponse(booking, booking.getFlight(), passengers));
        }
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/bookings/status")
    public ResponseEntity<?> getBookingsByStatus(@RequestParam BookingStatus status) {
        List<Booking> bookings = bookingRepository.findByStatus(status);
        List<BookingResponse> responses = new ArrayList<>();
        
        for (Booking booking : bookings) {
            List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
            responses.add(convertToBookingResponse(booking, booking.getFlight(), passengers));
        }
        
        return ResponseEntity.ok(responses);
    }
    
    @GetMapping("/bookings/date")
    public ResponseEntity<?> getBookingsByDate(@RequestParam String date) {
        LocalDateTime startDate = LocalDateTime.parse(date + "T00:00:00");
        LocalDateTime endDate = LocalDateTime.parse(date + "T23:59:59");
        
        List<Booking> bookings = bookingRepository.findByBookingDateBetween(startDate, endDate);
        List<BookingResponse> responses = new ArrayList<>();
        
        for (Booking booking : bookings) {
            List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
            responses.add(convertToBookingResponse(booking, booking.getFlight(), passengers));
        }
        
        return ResponseEntity.ok(responses);
    }
    
    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id, @RequestParam(required = false) String reason) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Update booking status
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setLastModified(LocalDateTime.now());
        booking.setCancellationReason(reason);
        bookingRepository.save(booking);
        
        // Update available seats
        Flight flight = booking.getFlight();
        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
        flight.setAvailableSeats(flight.getAvailableSeats() + passengers.size());
        flightRepository.save(flight);
        
        return ResponseEntity.ok(new MessageResponse("Booking cancelled successfully by admin", true));
    }
    
    @GetMapping("/bookings/report")
    public ResponseEntity<?> generateBookingReport() {
        // In a real application, this would generate a PDF report
        // For now, we'll just return all bookings
        List<Booking> bookings = bookingRepository.findAll();
        List<BookingResponse> responses = new ArrayList<>();
        
        for (Booking booking : bookings) {
            List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
            responses.add(convertToBookingResponse(booking, booking.getFlight(), passengers));
        }
        
        return ResponseEntity.ok(responses);
    }

    private String generateFlightNumber(String origin, String destination) {
        // Generate a flight number based on origin, destination and current timestamp
        String originCode = origin.substring(0, Math.min(origin.length(), 2)).toUpperCase();
        String destCode = destination.substring(0, Math.min(destination.length(), 2)).toUpperCase();
        String timestamp = String.valueOf(System.currentTimeMillis() % 10000);
        
        return "SK" + originCode + destCode + timestamp;
    }

    private FlightResponse convertToFlightResponse(Flight flight) {
        FlightResponse response = new FlightResponse();
        response.setId(flight.getId());
        response.setFlightNumber(flight.getFlightNumber());
        response.setOrigin(flight.getOrigin());
        response.setDestination(flight.getDestination());
        response.setDepartureTime(flight.getDepartureTime());
        response.setArrivalTime(flight.getArrivalTime());
        response.setTotalSeats(flight.getTotalSeats()); 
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
    
    private BookingResponse convertToBookingResponse(Booking booking, Flight flight, List<Passenger> passengers) {
        BookingResponse response = new BookingResponse();
        response.setId(booking.getId());
        response.setBookingReference(booking.getBookingReference());
        response.setBookingDate(booking.getBookingDate());
        response.setTotalPrice(booking.getTotalPrice());
        response.setStatus(booking.getStatus());
        response.setTravelClass(booking.getTravelClass());
        response.setContactEmail(booking.getContactEmail());
        response.setContactPhone(booking.getContactPhone());
        response.setEmailNotificationSent(booking.getEmailNotificationSent());
        response.setLastModified(booking.getLastModified());
        response.setCancellationReason(booking.getCancellationReason());
        
        // Convert flight
        FlightResponse flightResponse = convertToFlightResponse(flight);
        response.setFlight(flightResponse);
        
        // Convert passengers
        List<PassengerResponse> passengerResponses = passengers.stream()
                .map(this::convertToPassengerResponse)
                .collect(Collectors.toList());
        response.setPassengers(passengerResponses);
        
        return response;
    }
    
    private PassengerResponse convertToPassengerResponse(Passenger passenger) {
        PassengerResponse response = new PassengerResponse();
        response.setId(passenger.getId());
        response.setFirstName(passenger.getFirstName());
        response.setLastName(passenger.getLastName());
        response.setDateOfBirth(passenger.getDateOfBirth());
        response.setPassportNumber(passenger.getPassportNumber());
        response.setNationality(passenger.getNationality());
        response.setSeatNumber(passenger.getSeatNumber());
        response.setCheckedIn(passenger.getCheckedIn());
        response.setSpecialAssistance(passenger.getSpecialAssistance());
        response.setSpecialMeal(passenger.getSpecialMeal());
        return response;
    }
}
