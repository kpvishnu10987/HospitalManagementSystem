package com.hospital.management.controller.api;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.MedicalRecordRequest;
import com.hospital.management.model.MedicalRecord;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.service.MedicalRecordService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/medical-records")
@Validated
public class MedicalRecordRestController {

    private final MedicalRecordService medicalRecordService;
    private final AppointmentRepository appointmentRepository;

    public MedicalRecordRestController(MedicalRecordService medicalRecordService,
            AppointmentRepository appointmentRepository) {
        this.medicalRecordService = medicalRecordService;
        this.appointmentRepository = appointmentRepository;
    }

    @PostMapping
    public ResponseEntity<?> createOrUpdate(@Valid @RequestBody MedicalRecordRequest request, HttpSession session) {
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

        if (request.getAppointmentId() == null || appointmentRepository.findById(request.getAppointmentId())
                .filter(appt -> appt.getDoctor() != null && linkedDoctorId.equals(appt.getDoctor().getId()))
                .isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        MedicalRecord medicalRecord = medicalRecordService.createOrUpdateRecord(
                request.getAppointmentId(),
                request.getDiagnosis(),
                request.getPrescription(),
                request.getNotes());

        return ResponseEntity.status(HttpStatus.CREATED).body(medicalRecord);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<?> getByPatient(@PathVariable Long patientId, HttpSession session) {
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
            return ResponseEntity.ok(medicalRecordService.getRecordsForPatient(patientId));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
            if (linkedDoctorId == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Doctor account not linked"));
            }

            boolean doctorHasPatient = appointmentRepository.findByDoctorId(linkedDoctorId)
                    .stream()
                    .anyMatch(appt -> appt.getPatient() != null && patientId.equals(appt.getPatient().getId()));
            if (!doctorHasPatient) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Access denied"));
            }

            return ResponseEntity.ok(medicalRecordService.getRecordsForPatient(patientId));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Access denied"));
    }

    @GetMapping("/appointment/{appointmentId}")
    public ResponseEntity<?> getByAppointment(@PathVariable Long appointmentId, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in"));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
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
        } else if (SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
            if (linkedPatientId == null) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Patient account not linked"));
            }

            boolean isOwnAppointment = appointmentRepository.findById(appointmentId)
                    .filter(appt -> appt.getPatient() != null && linkedPatientId.equals(appt.getPatient().getId()))
                    .isPresent();
            if (!isOwnAppointment) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of("message", "Access denied"));
            }
        } else {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        return medicalRecordService.getByAppointment(appointmentId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Medical record not found")));
    }
}
