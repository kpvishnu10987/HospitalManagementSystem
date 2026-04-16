package com.hospital.management.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.AppointmentStatus;
import com.hospital.management.model.AppointmentType;
import com.hospital.management.model.Doctor;
import com.hospital.management.model.Patient;
import com.hospital.management.pattern.factory.AppointmentFactory;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.repository.DoctorRepository;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.service.AppointmentService;
import com.hospital.management.pattern.observer.NotificationEventManager;

@Service
@Transactional(readOnly = true)
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentFactory appointmentFactory;
    private final NotificationEventManager notificationEventManager;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, PatientRepository patientRepository,
            DoctorRepository doctorRepository, AppointmentFactory appointmentFactory, NotificationEventManager notificationEventManager) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentFactory = appointmentFactory;
        this.notificationEventManager = notificationEventManager;
    }

    @Override
    @Transactional
    public Appointment bookAppointment(Long patientId, Long doctorId, AppointmentType appointmentType,
            LocalDate appointmentDate, String appointmentTime, String symptoms) {

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found"));

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found"));

        Appointment appointment = appointmentFactory.createAppointment(
            patient,
            doctor,
            appointmentType,
            appointmentDate,
            appointmentTime,
            symptoms);

        Appointment savedAppointment = appointmentRepository.save(appointment);
        
        // Notify observers (Observer Pattern / OCP)
        notificationEventManager.notify(savedAppointment, "Your appointment with Dr. " + doctor.getName() + " on " + appointmentDate + " has been confirmed.");
        
        return savedAppointment;
    }

    @Override
    public List<Appointment> getAppointmentsForPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    @Transactional
    public Optional<Appointment> markAppointmentCompleted(Long appointmentId) {
        Optional<Appointment> appointmentOptional = appointmentRepository.findById(appointmentId);
        appointmentOptional.ifPresent(appointment -> {
            appointment.setStatus(AppointmentStatus.COMPLETED);
            appointmentRepository.save(appointment);
        });
        return appointmentOptional;
    }
}
