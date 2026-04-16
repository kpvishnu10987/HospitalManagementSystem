package com.hospital.management.controller.api;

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
import com.hospital.management.dto.BillRequest;
import com.hospital.management.model.Bill;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.BillRepository;
import com.hospital.management.service.BillingService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/billing")
@Validated
public class BillingRestController {

    private final BillingService billingService;
    private final BillRepository billRepository;

    public BillingRestController(BillingService billingService, BillRepository billRepository) {
        this.billingService = billingService;
        this.billRepository = billRepository;
    }

    @PostMapping("/generate")
    public ResponseEntity<?> generateBill(@Valid @RequestBody BillRequest request, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Not logged in"));
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        Bill bill = billingService.generateBill(
                request.getAppointmentId(),
                request.getConsultationFee(),
                request.getMedicineFee(),
                request.getLabFee());

        return ResponseEntity.status(HttpStatus.CREATED).body(bill);
    }

    @GetMapping("/appointment/{appointmentId}")
        public ResponseEntity<?> getByAppointment(@PathVariable Long appointmentId, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Not logged in"));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            return billingService.getBillByAppointment(appointmentId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Bill not found")));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
            if (linkedPatientId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Patient account not linked"));
            }

            return billRepository.findByAppointmentId(appointmentId)
                .filter(bill -> bill.getPatient() != null && linkedPatientId.equals(bill.getPatient().getId()))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Bill not found")));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of("message", "Access denied"));
        }

        @GetMapping("/{billId}")
        public ResponseEntity<?> getById(@PathVariable Long billId, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Not logged in"));
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            return billingService.getBillById(billId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Bill not found")));
    }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
            if (linkedPatientId == null) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(Map.of("message", "Patient account not linked"));
            }

            return billRepository.findById(billId)
                .filter(bill -> bill.getPatient() != null && linkedPatientId.equals(bill.getPatient().getId()))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Bill not found")));
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN)
            .body(Map.of("message", "Access denied"));
    }
}
