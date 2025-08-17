package com.skyway.airline.controller;

import com.skyway.airline.model.*;
import com.skyway.airline.payload.request.BookingRequest;
import com.skyway.airline.payload.request.PassengerRequest;
import com.skyway.airline.payload.response.BookingResponse;
import com.skyway.airline.payload.response.FlightResponse;
import com.skyway.airline.payload.response.MessageResponse;
import com.skyway.airline.payload.response.PassengerResponse;
import com.skyway.airline.repository.BookingRepository;
import com.skyway.airline.repository.FlightRepository;
import com.skyway.airline.repository.PassengerRepository;
import com.skyway.airline.repository.UserRepository;
import com.skyway.airline.security.services.UserDetailsImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private FlightRepository flightRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PassengerRepository passengerRepository;

    @PostMapping
    @Transactional
    public ResponseEntity<?> createBooking(@Valid @RequestBody BookingRequest bookingRequest, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Flight flight = flightRepository.findById(bookingRequest.getFlightId())
                .orElseThrow(() -> new RuntimeException("Flight not found"));

        // Check if there are enough seats available
        if (flight.getAvailableSeats() < bookingRequest.getPassengers().size()) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Not enough seats available for this flight", false));
        }

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setFlight(flight);
        booking.setBookingReference(generateBookingReference());
        booking.setBookingDate(LocalDateTime.now());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setTravelClass(bookingRequest.getTravelClass());
        booking.setContactEmail(bookingRequest.getContactEmail());
        booking.setContactPhone(bookingRequest.getContactPhone());

        // Calculate total price based on travel class
        BigDecimal pricePerSeat;
        switch (bookingRequest.getTravelClass()) {
            case BUSINESS:
                pricePerSeat = flight.getBusinessPrice();
                break;
            case FIRST:
                pricePerSeat = flight.getFirstClassPrice();
                break;
            default:
                pricePerSeat = flight.getEconomyPrice();
        }

        BigDecimal totalPrice = pricePerSeat.multiply(BigDecimal.valueOf(bookingRequest.getPassengers().size()));
        booking.setTotalPrice(totalPrice);

        // Save booking to get ID
        booking = bookingRepository.save(booking);

        // Create passengers
        List<Passenger> passengers = new ArrayList<>();
        for (PassengerRequest passengerRequest : bookingRequest.getPassengers()) {
            Passenger passenger = new Passenger();
            passenger.setFirstName(passengerRequest.getFirstName());
            passenger.setLastName(passengerRequest.getLastName());
            passenger.setDateOfBirth(passengerRequest.getDateOfBirth());
            passenger.setPassportNumber(passengerRequest.getPassportNumber());
            passenger.setNationality(passengerRequest.getNationality());
            passenger.setBooking(booking);
            passenger.setSpecialAssistance(passengerRequest.getSpecialAssistance());
            passenger.setSpecialMeal(passengerRequest.getSpecialMeal());
            passengers.add(passenger);
        }

        // Save passengers
        passengerRepository.saveAll(passengers);

        // Update available seats
        flight.setAvailableSeats(flight.getAvailableSeats() - passengers.size());
        flightRepository.save(flight);

        // Return booking response
        BookingResponse response = convertToBookingResponse(booking, flight, passengers);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Check if the booking belongs to the authenticated user or if the user is an admin
        if (!booking.getUser().getId().equals(userDetails.getId()) && 
            !userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403)
                    .body(new MessageResponse("You don't have permission to access this booking", false));
        }
        
        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
        BookingResponse response = convertToBookingResponse(booking, booking.getFlight(), passengers);
        
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @Valid @RequestBody BookingRequest bookingRequest, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Check if the booking belongs to the authenticated user
        if (!booking.getUser().getId().equals(userDetails.getId())) {
            return ResponseEntity.status(403)
                    .body(new MessageResponse("You don't have permission to modify this booking", false));
        }
        
      
        if (booking.getFlight().getDepartureTime().minusHours(24).isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Booking cannot be modified within 24 hours of departure", false));
        }
        
        // Update contact information
        booking.setContactEmail(bookingRequest.getContactEmail());
        booking.setContactPhone(bookingRequest.getContactPhone());
        booking.setLastModified(LocalDateTime.now());
        
        bookingRepository.save(booking);
        
        // Get updated passengers
        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
        BookingResponse response = convertToBookingResponse(booking, booking.getFlight(), passengers);
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<?> cancelBooking(@PathVariable Long id, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Check if the booking belongs to the authenticated user
        if (!booking.getUser().getId().equals(userDetails.getId()) && 
            !userDetails.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403)
                    .body(new MessageResponse("You don't have permission to cancel this booking", false));
        }
        
        // Check if the booking can be cancelled (not too close to departure)
        if (booking.getFlight().getDepartureTime().minusHours(24).isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest()
                    .body(new MessageResponse("Booking cannot be cancelled within 24 hours of departure", false));
        }
        
        // Update booking status
        booking.setStatus(BookingStatus.CANCELLED);
        booking.setLastModified(LocalDateTime.now());
        bookingRepository.save(booking);
        
        // Update available seats
        Flight flight = booking.getFlight();
        List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
        flight.setAvailableSeats(flight.getAvailableSeats() + passengers.size());
        flightRepository.save(flight);
        
        return ResponseEntity.ok(new MessageResponse("Booking cancelled successfully", true));
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUserBookings(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Booking> bookings = bookingRepository.findByUser(user);
        List<BookingResponse> responses = new ArrayList<>();
        
        for (Booking booking : bookings) {
            List<Passenger> passengers = passengerRepository.findByBookingId(booking.getId());
            responses.add(convertToBookingResponse(booking, booking.getFlight(), passengers));
        }
        
        return ResponseEntity.ok(responses);
    }

    private String generateBookingReference() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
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
        
        // Convert flight
        FlightResponse flightResponse = new FlightResponse();
        flightResponse.setId(flight.getId());
        flightResponse.setFlightNumber(flight.getFlightNumber());
        flightResponse.setOrigin(flight.getOrigin());
        flightResponse.setDestination(flight.getDestination());
        flightResponse.setDepartureTime(flight.getDepartureTime());
        flightResponse.setArrivalTime(flight.getArrivalTime());
        flightResponse.setStatus(flight.getStatus());
        flightResponse.setAircraft(flight.getAircraft());
        flightResponse.setTerminal(flight.getTerminal());
        flightResponse.setGate(flight.getGate());
        
        // Calculate duration in minutes
        long durationMinutes = java.time.Duration.between(
                flight.getDepartureTime(), flight.getArrivalTime()).toMinutes();
        flightResponse.setDurationMinutes(durationMinutes);
        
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
