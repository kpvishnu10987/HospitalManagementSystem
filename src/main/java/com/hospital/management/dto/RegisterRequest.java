package com.hospital.management.dto;

import com.hospital.management.model.UserRole;

import jakarta.validation.constraints.NotBlank;

public class RegisterRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String fullName;

    private UserRole role;

    private Long linkedPatientId;

    private Long linkedDoctorId;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Long getLinkedPatientId() {
        return linkedPatientId;
    }

    public void setLinkedPatientId(Long linkedPatientId) {
        this.linkedPatientId = linkedPatientId;
    }

    public Long getLinkedDoctorId() {
        return linkedDoctorId;
    }

    public void setLinkedDoctorId(Long linkedDoctorId) {
        this.linkedDoctorId = linkedDoctorId;
    }
}
