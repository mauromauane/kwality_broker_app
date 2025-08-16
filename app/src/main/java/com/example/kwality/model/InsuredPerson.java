package com.example.kwality.model;

import java.io.Serializable;

public class InsuredPerson implements Serializable {
    private String fullName;
    private String nationalId;
    private String gender;
    private String birthDate;
    private String phoneNumber;
    private String altPhoneNumber;
    private String email;
    private String address;

    // Getters
    public String getFullName() {
        return fullName;
    }

    public String getNationalId() {
        return nationalId;
    }

    public String getGender() {
        return gender;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getAltPhoneNumber() {
        return altPhoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }
}
