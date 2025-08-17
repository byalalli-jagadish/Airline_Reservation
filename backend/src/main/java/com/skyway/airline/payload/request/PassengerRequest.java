package com.skyway.airline.payload.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;

import java.time.LocalDate;

public class PassengerRequest {
    @NotBlank
    private String firstName;

    @NotBlank
    private String lastName;

    @Past
    private LocalDate dateOfBirth;

    private String passportNumber;

    private String nationality;

    private Boolean specialAssistance = false;

    private String specialMeal;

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
