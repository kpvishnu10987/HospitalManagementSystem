package com.hospital.management.controller.api;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.AppointmentRequest;
import com.hospital.management.model.Appointment;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.service.AppointmentService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/appointments")
@Validated
public class AppointmentRestController {

    private final AppointmentService appointmentService;
    private final AppointmentRepository appointmentRepository;

    public AppointmentRestController(AppointmentService appointmentService, AppointmentRepository appointmentRepository) {
        this.appointmentService = appointmentService;
        this.appointmentRepository = appointmentRepository;
    }

    @PostMapping
    public ResponseEntity<?> bookAppointment(@Valid @RequestBody AppointmentRequest request, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in"));
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
        if (linkedPatientId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Patient account not linked"));
        }

        Appointment appointment = appointmentService.bookAppointment(
                linkedPatientId,
                request.getDoctorId(),
                request.getAppointmentType(),
                request.getAppointmentDate(),
                request.getAppointmentTime(),
                request.getSymptoms());

        return ResponseEntity.status(HttpStatus.CREATED).body(appointment);
    }

    @GetMapping
    public ResponseEntity<?> getAllAppointments(HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in"));
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
        if (linkedDoctorId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Doctor account not linked"));
        }

        return ResponseEntity.ok(appointmentRepository.findByDoctorId(linkedDoctorId));
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getAppointmentsForPatient(@PathVariable Long patientId, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in"));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
            if (linkedPatientId == null || !linkedPatientId.equals(patientId)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Access denied"));
            }
            return ResponseEntity.ok(appointmentService.getAppointmentsForPatient(patientId));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
            if (linkedDoctorId == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Doctor account not linked"));
            }

            List<Appointment> appointments = appointmentRepository.findByDoctorId(linkedDoctorId)
                    .stream()
                    .filter(appt -> appt.getPatient() != null && patientId.equals(appt.getPatient().getId()))
                    .toList();
            return ResponseEntity.ok(appointments);
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Access denied"));
    }

    @PutMapping("/{appointmentId}/complete")
    public ResponseEntity<?> markCompleted(@PathVariable Long appointmentId, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in"));
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
        if (linkedDoctorId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Doctor account not linked"));
        }

        boolean isOwnAppointment = appointmentRepository.findById(appointmentId)
                .filter(appt -> appt.getDoctor() != null && linkedDoctorId.equals(appt.getDoctor().getId()))
                .isPresent();
        if (!isOwnAppointment) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        return appointmentService.markAppointmentCompleted(appointmentId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Appointment not found")));
    }
}
