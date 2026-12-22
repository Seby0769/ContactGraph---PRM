package org.example.backend.dto;

import org.example.backend.model.Profile;

import java.time.LocalDate;

public class ProfileResponse_DTO {
    Long id;
    String lastName;
    String firstName;
    LocalDate dateOfBirth;
    String gender;
    String occupation;
    String city;

    public ProfileResponse_DTO(Profile profile) {
        this.id = profile.getId();
        this.lastName = profile.getLastName();
        this.firstName = profile.getFirstName();
        this.dateOfBirth = profile.getDateOfBirth();
        this.gender = profile.getGender();
        this.occupation = profile.getOccupation();
        this.city = profile.getCity();
    }

    public Long getId() {
        return id;
    }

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
