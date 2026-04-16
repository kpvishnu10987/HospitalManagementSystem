package com.hospital.management.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, unique = true)
    private String username;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @NotBlank
    @Column(nullable = false)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(name = "linked_patient_id")
    private Long linkedPatientId;

    @Column(name = "linked_doctor_id")
    private Long linkedDoctorId;

    public User() {
    }

    public User(Long id, String username, String password, String fullName, UserRole role, Long linkedPatientId,
            Long linkedDoctorId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.role = role;
        this.linkedPatientId = linkedPatientId;
        this.linkedDoctorId = linkedDoctorId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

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
