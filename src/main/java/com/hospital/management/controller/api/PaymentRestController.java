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
import com.hospital.management.dto.PaymentRequest;
import com.hospital.management.model.Payment;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.BillRepository;
import com.hospital.management.service.PaymentService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
@Validated
public class PaymentRestController {

    private final PaymentService paymentService;
    private final BillRepository billRepository;

    public PaymentRestController(PaymentService paymentService, BillRepository billRepository) {
        this.paymentService = paymentService;
        this.billRepository = billRepository;
    }

    @PostMapping("/pay")
    public ResponseEntity<?> payBill(@Valid @RequestBody PaymentRequest request, HttpSession session) {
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

        if (request.getBillId() == null || billRepository.findById(request.getBillId())
                .filter(bill -> bill.getPatient() != null && linkedPatientId.equals(bill.getPatient().getId()))
                .isEmpty()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        Payment payment = paymentService.makePayment(
                request.getBillId(),
                request.getAmountPaid(),
                request.getPaymentMethod());

        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
    }

    @GetMapping("/bill/{billId}")
    public ResponseEntity<?> getByBill(@PathVariable Long billId, HttpSession session) {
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

        boolean isOwnBill = billRepository.findById(billId)
                .filter(bill -> bill.getPatient() != null && linkedPatientId.equals(bill.getPatient().getId()))
                .isPresent();
        if (!isOwnBill) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("message", "Access denied"));
        }

        return paymentService.getPaymentByBill(billId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Payment not found")));
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<?> getById(@PathVariable Long paymentId, HttpSession session) {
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

        return paymentService.getPaymentById(paymentId)
                .<ResponseEntity<?>>map(payment -> {
                    if (payment.getBill() == null || payment.getBill().getPatient() == null
                            || !linkedPatientId.equals(payment.getBill().getPatient().getId())) {
                        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                                .body(Map.of("message", "Access denied"));
                    }
                    return ResponseEntity.ok(payment);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Payment not found")));
    }
}
