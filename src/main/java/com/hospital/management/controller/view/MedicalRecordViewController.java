package com.hospital.management.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.MedicalRecordRequest;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.service.MedicalRecordService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/medical-records")
public class MedicalRecordViewController {

    private final MedicalRecordService medicalRecordService;
    private final AppointmentRepository appointmentRepository;

    public MedicalRecordViewController(MedicalRecordService medicalRecordService,
            AppointmentRepository appointmentRepository) {
        this.medicalRecordService = medicalRecordService;
        this.appointmentRepository = appointmentRepository;
    }

    @GetMapping("/update")
    public String updatePage(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            return accessDenied(model, "Only DOCTOR users can update medical records.");
        }

        Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
        if (linkedDoctorId == null) {
            return accessDenied(model, "This DOCTOR account is not linked to a doctor record.");
        }

        model.addAttribute("medicalRecordRequest", new MedicalRecordRequest());
        model.addAttribute("appointments", appointmentRepository.findByDoctorId(linkedDoctorId));
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "medical-record-update";
    }

    @PostMapping("/update")
    public String updateRecord(@ModelAttribute MedicalRecordRequest request, HttpSession session,
            RedirectAttributes redirectAttributes) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            redirectAttributes.addFlashAttribute("error", "Access denied");
            return "redirect:/dashboard";
        }

        Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
        if (linkedDoctorId == null) {
            redirectAttributes.addFlashAttribute("error", "Doctor account not linked to doctor record");
            return "redirect:/dashboard";
        }

        if (request.getAppointmentId() == null || appointmentRepository.findById(request.getAppointmentId())
                .filter(appt -> appt.getDoctor() != null && linkedDoctorId.equals(appt.getDoctor().getId()))
                .isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Access denied: appointment not assigned to you");
            return "redirect:/medical-records/update";
        }

        try {
            medicalRecordService.createOrUpdateRecord(
                    request.getAppointmentId(),
                    request.getDiagnosis(),
                    request.getPrescription(),
                    request.getNotes());
            redirectAttributes.addFlashAttribute("success", "Medical record saved successfully");
        } catch (Exception exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/medical-records/update";
    }

    @GetMapping("/patient/{patientId}")
    public String patientRecords(@PathVariable Long patientId, HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
            if (linkedPatientId == null || !linkedPatientId.equals(patientId)) {
                return accessDenied(model, "Access denied: patients can only view their own medical records.");
            }
        } else if (SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
            if (linkedDoctorId == null) {
                return accessDenied(model, "This DOCTOR account is not linked to a doctor record.");
            }

            boolean doctorHasPatient = appointmentRepository.findByDoctorId(linkedDoctorId)
                    .stream()
                    .anyMatch(appt -> appt.getPatient() != null && patientId.equals(appt.getPatient().getId()));
            if (!doctorHasPatient) {
                return accessDenied(model, "Access denied: you can only view records for your own patients.");
            }
        } else {
            return accessDenied(model, "Access denied");
        }

        model.addAttribute("records", medicalRecordService.getRecordsForPatient(patientId));
        model.addAttribute("patientId", patientId);
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "medical-record-list";
    }

    private String accessDenied(Model model, String message) {
        model.addAttribute("message", message);
        return "access-denied";
    }
}
