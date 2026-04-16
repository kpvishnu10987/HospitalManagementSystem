package com.hospital.management.config;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.hospital.management.model.Doctor;
import com.hospital.management.model.Patient;
import com.hospital.management.model.User;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.DoctorRepository;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.repository.UserRepository;

@Component
public class BootstrapAdminRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    public BootstrapAdminRunner(UserRepository userRepository, PatientRepository patientRepository,
            DoctorRepository doctorRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        boolean hasAdmin = userRepository.findAll()
                .stream()
                .anyMatch(u -> u.getRole() == UserRole.ADMIN);
        if (hasAdmin) {
            repairLinkedAccounts();
            return;
        }

        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setFullName("System Admin");
        admin.setRole(UserRole.ADMIN);
        admin.setLinkedDoctorId(null);
        admin.setLinkedPatientId(null);

        userRepository.save(admin);
        repairLinkedAccounts();
    }

    private void repairLinkedAccounts() {
        for (User user : userRepository.findAll()) {
            if (user.getRole() == UserRole.PATIENT) {
                Long linkedPatientId = user.getLinkedPatientId();
                if (linkedPatientId == null || !patientRepository.existsById(linkedPatientId)) {
                    Patient patient = new Patient();
                    patient.setName(user.getFullName());
                    patient.setAge(30);
                    patient.setGender("Not Specified");
                    patient.setPhoneNumber("0000000000");
                    user.setLinkedPatientId(patientRepository.save(patient).getId());
                    userRepository.save(user);
                }
            } else if (user.getRole() == UserRole.DOCTOR) {
                Long linkedDoctorId = user.getLinkedDoctorId();
                if (linkedDoctorId == null || !doctorRepository.existsById(linkedDoctorId)) {
                    Doctor doctor = new Doctor();
                    doctor.setName(user.getFullName());
                    doctor.setSpecialization("General Medicine");
                    doctor.setEmail(user.getUsername() + "@hospital.local");
                    user.setLinkedDoctorId(doctorRepository.save(doctor).getId());
                    userRepository.save(user);
                }
            }
        }
    }
}
