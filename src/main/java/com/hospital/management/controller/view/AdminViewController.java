package com.hospital.management.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.model.UserRole;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.repository.BillRepository;
import com.hospital.management.repository.DoctorRepository;
import com.hospital.management.repository.PatientRepository;
import com.hospital.management.repository.PaymentRepository;
import com.hospital.management.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminViewController {

    private final UserRepository userRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final BillRepository billRepository;
    private final PaymentRepository paymentRepository;

    public AdminViewController(UserRepository userRepository, PatientRepository patientRepository,
            DoctorRepository doctorRepository, AppointmentRepository appointmentRepository, BillRepository billRepository,
            PaymentRepository paymentRepository) {
        this.userRepository = userRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.billRepository = billRepository;
        this.paymentRepository = paymentRepository;
    }

    @GetMapping("/users")
    public String manageUsers(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            return accessDenied(model, "Only ADMIN users can manage users.");
        }

        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "manage-users";
    }

    @GetMapping("/reports")
    public String reports(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            return accessDenied(model, "Only ADMIN users can view reports.");
        }

        model.addAttribute("userCount", userRepository.count());
        model.addAttribute("patientCount", patientRepository.count());
        model.addAttribute("doctorCount", doctorRepository.count());
        model.addAttribute("appointmentCount", appointmentRepository.count());
        model.addAttribute("billCount", billRepository.count());
        model.addAttribute("paymentCount", paymentRepository.count());
        model.addAttribute("role", session.getAttribute(SessionRoleUtil.ATTR_ROLE));
        return "admin-reports";
    }

    @PostMapping("/users/delete")
    public String deleteUser(Long userId, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }
        if (!SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            redirectAttributes.addFlashAttribute("error", "Access denied");
            return "redirect:/dashboard";
        }

        try {
            userRepository.deleteById(userId);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to delete user: " + e.getMessage());
        }
        return "redirect:/admin/users";
    }

    private String accessDenied(Model model, String message) {
        model.addAttribute("message", message);
        return "access-denied";
    }
}
