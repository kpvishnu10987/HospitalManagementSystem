package com.hospital.management.controller.view;

import com.hospital.management.model.Patient;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.AppointmentRequest;
import com.hospital.management.model.AppointmentType;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.repository.DoctorRepository;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.service.AppointmentService;

import jakarta.servlet.http.HttpSession;

import com.hospital.management.pattern.strategy.DoctorSearchContext;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;
import com.hospital.management.model.Doctor;

@Controller
@RequestMapping("/appointments")
public class AppointmentViewController {

    private final AppointmentService appointmentService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final DoctorSearchContext doctorSearchContext;

    public AppointmentViewController(AppointmentService appointmentService, PatientRepository patientRepository,
            DoctorRepository doctorRepository, AppointmentRepository appointmentRepository, DoctorSearchContext doctorSearchContext) {
        this.appointmentService = appointmentService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.doctorSearchContext = doctorSearchContext;
    }

    @GetMapping("/book")
    public String bookingPage(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String searchType,
            HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (!SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            return accessDenied(model, "Only PATIENT users can book appointments.");
        }

        Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
        if (linkedPatientId == null) {
            return accessDenied(model, "This PATIENT account is not linked to a patient record.");
        }

        Patient patient = patientRepository.findById(linkedPatientId)
            .orElse(null);
        if (patient == null) {
            return accessDenied(model, "Linked patient record not found. Please contact ADMIN.");
        }

        AppointmentRequest appointmentRequest = new AppointmentRequest();
        appointmentRequest.setPatientId(linkedPatientId);
        
        List<Doctor> allDoctors = doctorRepository.findAll();
        List<Doctor> filteredDoctors = doctorSearchContext.search(allDoctors, searchType, search);

        model.addAttribute("appointmentRequest", appointmentRequest);
        model.addAttribute("patient", patient);
        model.addAttribute("doctors", filteredDoctors);
        model.addAttribute("searchQuery", search);
        model.addAttribute("searchType", searchType);
        model.addAttribute("appointmentTypes", AppointmentType.values());
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "appointment-book";
    }

    @PostMapping("/book")
    public String bookAppointment(@ModelAttribute AppointmentRequest request, HttpSession session,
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

        try {
            appointmentService.bookAppointment(
                    linkedPatientId,
                    request.getDoctorId(),
                    request.getAppointmentType(),
                    request.getAppointmentDate(),
                    request.getAppointmentTime(),
                    request.getSymptoms());
            redirectAttributes.addFlashAttribute("success", "Appointment booked successfully");
        } catch (Exception exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
        }
        return "redirect:/appointments/book";
    }

    @GetMapping("/list")
    public String listAppointments(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        if (SessionRoleUtil.hasAnyRole(session, UserRole.PATIENT)) {
            Long linkedPatientId = SessionRoleUtil.getLinkedPatientId(session);
            if (linkedPatientId == null) {
                return accessDenied(model, "This PATIENT account is not linked to a patient record.");
            }
            model.addAttribute("appointments", appointmentService.getAppointmentsForPatient(linkedPatientId));
            model.addAttribute("listTitle", "My Appointments");
        } else if (SessionRoleUtil.hasAnyRole(session, UserRole.DOCTOR)) {
            Long linkedDoctorId = SessionRoleUtil.getLinkedDoctorId(session);
            if (linkedDoctorId == null) {
                return accessDenied(model, "This DOCTOR account is not linked to a doctor record.");
            }
            model.addAttribute("appointments", appointmentRepository.findByDoctorId(linkedDoctorId));
            model.addAttribute("listTitle", "Doctor Appointments");
        } else {
            return accessDenied(model, "Access denied");
        }

        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "appointment-list";
    }

    private String accessDenied(Model model, String message) {
        model.addAttribute("message", message);
        return "access-denied";
    }
}
