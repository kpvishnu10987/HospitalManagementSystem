package com.hospital.management.service.impl;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.management.model.Doctor;
import com.hospital.management.model.Patient;
import com.hospital.management.model.User;
import com.hospital.management.model.UserRole;
import com.hospital.management.pattern.prototype.UserPrototypeRegistry;
import com.hospital.management.repository.DoctorRepository;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.repository.UserRepository;
import com.hospital.management.service.AuthenticationService;

@Service
@Transactional(readOnly = true)
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final UserPrototypeRegistry userPrototypeRegistry;

    public AuthenticationServiceImpl(UserRepository userRepository, PatientRepository patientRepository,
            DoctorRepository doctorRepository, UserPrototypeRegistry userPrototypeRegistry) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.userPrototypeRegistry = userPrototypeRegistry;
    }

    @Override
    public Optional<User> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password));
    }

    @Override
    @Transactional
    public User registerUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (user.getRole() == null) {
            user.setRole(UserRole.PATIENT);
        }

        if (user.getRole() == UserRole.PATIENT) {
            Long patientId = user.getLinkedPatientId();
            if (patientId == null || patientRepository.existsById(patientId)) {
                if (patientId == null) {
                    Patient patient = new Patient();
                    patient.setName(user.getFullName());
                    patient.setAge(30);
                    patient.setGender("Not Specified");
                    patient.setPhoneNumber("0000000000");
                    patientId = patientRepository.save(patient).getId();
                }
            } else {
                Patient patient = new Patient();
                patient.setName(user.getFullName());
                patient.setAge(30);
                patient.setGender("Not Specified");
                patient.setPhoneNumber("0000000000");
                patientId = patientRepository.save(patient).getId();
            }
            user.setLinkedPatientId(patientId);
            user.setLinkedDoctorId(null);
        } else if (user.getRole() == UserRole.DOCTOR) {
            Long doctorId = user.getLinkedDoctorId();
            if (doctorId == null || doctorRepository.existsById(doctorId)) {
                if (doctorId == null) {
                    Doctor doctor = new Doctor();
                    doctor.setName(user.getFullName());
                    doctor.setSpecialization("General Medicine");
                    doctor.setEmail(user.getUsername() + "@hospital.local");
                    doctorId = doctorRepository.save(doctor).getId();
                }
            } else {
                Doctor doctor = new Doctor();
                doctor.setName(user.getFullName());
                doctor.setSpecialization("General Medicine");
                doctor.setEmail(user.getUsername() + "@hospital.local");
                doctorId = doctorRepository.save(doctor).getId();
            }
            user.setLinkedDoctorId(doctorId);
            user.setLinkedPatientId(null);
        } else {
            user.setLinkedPatientId(null);
            user.setLinkedDoctorId(null);
        }

        User clonedUser = userPrototypeRegistry.cloneFrom(user);
        return userRepository.save(clonedUser);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
