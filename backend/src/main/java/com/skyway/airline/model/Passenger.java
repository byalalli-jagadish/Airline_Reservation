package com.skyway.airline.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

@Entity
@Table(name = "passengers")
public class Passenger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    private LocalDate dateOfBirth;

    private String passportNumber;

    private String nationality;

    @ManyToOne
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    private String seatNumber;

    private Boolean checkedIn = false;

    private Boolean specialAssistance = false;

    private String specialMeal;
    
    public Passenger() {
    }

    public Passenger(Long id, String firstName, String lastName, LocalDate dateOfBirth, String passportNumber,
                    String nationality, Booking booking, String seatNumber, Boolean checkedIn,
                    Boolean specialAssistance, String specialMeal) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dateOfBirth;
        this.passportNumber = passportNumber;
        this.nationality = nationality;
        this.booking = booking;
        this.seatNumber = seatNumber;
        this.checkedIn = checkedIn;
        this.specialAssistance = specialAssistance;
        this.specialMeal = specialMeal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPassportNumber() {
        return passportNumber;
    }

    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public Boolean getCheckedIn() {
        return checkedIn;
    }

    public void setCheckedIn(Boolean checkedIn) {
        this.checkedIn = checkedIn;
    }

    public Boolean getSpecialAssistance() {
        return specialAssistance;
    }

    public void setSpecialAssistance(Boolean specialAssistance) {
        this.specialAssistance = specialAssistance;
    }

    public String getSpecialMeal() {
        return specialMeal;
    }

    public void setSpecialMeal(String specialMeal) {
        this.specialMeal = specialMeal;
    }
}
