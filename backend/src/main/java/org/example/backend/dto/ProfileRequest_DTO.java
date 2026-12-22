package org.example.backend.dto;

import java.time.LocalDate;

public class ProfileRequest_DTO {
    String lastName;
    String firstName;
    LocalDate dateOfBirth;
    String gender;
    String occupation;
    String city;

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public String getOccupation() {
        return occupation;
    }

    public String getCity() {
        return city;
    }
}
