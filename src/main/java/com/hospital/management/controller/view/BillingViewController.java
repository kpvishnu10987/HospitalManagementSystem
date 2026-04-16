package com.hospital.management.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.BillRequest;
import com.hospital.management.dto.PaymentRequest;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.repository.BillRepository;
import com.hospital.management.repository.PaymentRepository;
import com.hospital.management.service.BillingService;
import com.hospital.management.service.PaymentService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/billing")
public class BillingViewController {

    private final BillingService billingService;
    private final PaymentService paymentService;
    private final AppointmentRepository appointmentRepository;
    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;

    public BillingViewController(BillingService billingService, PaymentService paymentService,
            AppointmentRepository appointmentRepository, BillRepository billRepository,
            PaymentRepository paymentRepository) {
        this.billingService = billingService;
        this.paymentService = paymentService;
        this.appointmentRepository = appointmentRepository;
        this.billRepository = billRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/generate")
    public String billGenerationPage(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            return accessDenied(model, "Only ADMIN users can generate bills.");
        }

        model.addAttribute("billRequest", new BillRequest());
        model.addAttribute("appointments", appointmentRepository.findAll());
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "bill-generate";
    }

    @PostMapping("/generate")
    public String generateBill(@ModelAttribute BillRequest request, HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "Access denied");
            return "redirect:/dashboard";
        }

        try {
            billingService.generateBill(
                    request.getAppointmentId(),
                    request.getConsultationFee(),
                    request.getMedicineFee(),
                    request.getLabFee());
            redirectAttributes.addFlashAttribute("success", "Bill generated successfully");
        } catch (Exception exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/billing/generate";
    }

    @GetMapping("/pay")
    public String paymentPage(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            return accessDenied(model, "Only PATIENT users can make payments.");
        }

        Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
        if (linkedPatientId == null) {
            return accessDenied(model, "This PATIENT account is not linked to a patient record.");
        }

        model.addAttribute("paymentRequest", new PaymentRequest());
        model.addAttribute("bills", billRepository.findByPatientId(linkedPatientId));
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "payment-form";
    }

    @PostMapping("/pay")
    public String payBill(@ModelAttribute PaymentRequest request, HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            redirectAttributes.addFlashAttribute("error", "Access denied");
            return "redirect:/dashboard";
        }

        Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
        if (linkedPatientId == null) {
            redirectAttributes.addFlashAttribute("error", "Patient account not linked to patient record");
            return "redirect:/dashboard";
        }

        if (request.getBillId() == null || billRepository.findById(request.getBillId())
                .filter(bill -> bill.getPatient() != null && linkedPatientId.equals(bill.getPatient().getId()))
                .isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Access denied: bill does not belong to you");
            return "redirect:/billing/pay";
        }

        try {
            paymentService.makePayment(
                    request.getBillId(),
                    request.getAmountPaid(),
                    request.getPaymentMethod());
            redirectAttributes.addFlashAttribute("success", "Payment recorded successfully");
        } catch (Exception exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/billing/pay";
    }

    @GetMapping("/payments")
    public String paymentHistory(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            return accessDenied(model, "Only PATIENT users can view payment history.");
        }

        Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
        if (linkedPatientId == null) {
            return accessDenied(model, "This PATIENT account is not linked to a patient record.");
        }

        model.addAttribute("payments", paymentRepository.findByBillPatientId(linkedPatientId));
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "payment-history";
    }

    private String accessDenied(Model model, String message) {
        model.addAttribute("message", message);
        return "access-denied";
    }

    @GetMapping("/receipt/{paymentId}")
    public org.springframework.http.ResponseEntity<byte[]> downloadReceipt(@org.springframework.web.bind.annotation.PathVariable Long paymentId, HttpSession session) {
        if (!SessionRoleUtil.isLoggedIn(session) || !SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            return org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.FORBIDDEN).build();
        }

        Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
        return paymentRepository.findById(paymentId)
                .filter(payment -> payment.getBill() != null && payment.getBill().getPatient() != null && linkedPatientId.equals(payment.getBill().getPatient().getId()))
                .map(payment -> {
                    String receiptText = "HOSPITAL MANAGEMENT SYSTEM\n" +
                            "--------------------------\n" +
                            "RECEIPT\n" +
                            "Payment ID: " + payment.getId() + "\n" +
                            "Bill ID: " + payment.getBill().getId() + "\n" +
                            "Patient Name: " + payment.getBill().getPatient().getName() + "\n" +
                            "Amount Paid: $" + payment.getAmountPaid() + "\n" +
                            "Payment Method: " + payment.getPaymentMethod() + "\n" +
                            "Date: " + payment.getPaymentDate() + "\n" +
                            "Status: " + payment.getStatus() + "\n" +
                            "--------------------------\n" +
                            "Thank you!";
                    byte[] content = receiptText.getBytes(java.nio.charset.StandardCharsets.UTF_8);

                    org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
                    headers.setContentType(org.springframework.http.MediaType.TEXT_PLAIN);
                    headers.setContentDispositionFormData("attachment", "receipt_" + payment.getId() + ".txt");

                    return new org.springframework.http.ResponseEntity<>(content, headers, org.springframework.http.HttpStatus.OK);
                })
                .orElse(org.springframework.http.ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).build());
    }
}
