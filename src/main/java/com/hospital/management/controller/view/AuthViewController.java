package com.hospital.management.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.LoginRequest;
import com.hospital.management.dto.RegisterRequest;
import com.hospital.management.model.User;
import com.hospital.management.model.UserRole;
import com.hospital.management.service.AuthenticationService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AuthViewController {

    private final AuthenticationService authenticationService;

    public AuthViewController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        if (session.getAttribute("loggedInUserId") != null) {
            return "redirect:/dashboard";
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@ModelAttribute LoginRequest request, HttpSession session, RedirectAttributes redirectAttributes) {
        return authenticationService.login(request.getUsername(), request.getPassword())
                .map(user -> {
                    session.setAttribute("loggedInUserId", user.getId());
                    session.setAttribute("loggedInUsername", user.getUsername());
                    session.setAttribute("loggedInUserRole", user.getRole().name());
                    session.setAttribute("loggedInFullName", user.getFullName());
                    session.setAttribute(SessionRoleUtil.ATTR_LINKED_PATIENT_ID, user.getLinkedPatientId());
                    session.setAttribute(SessionRoleUtil.ATTR_LINKED_DOCTOR_ID, user.getLinkedDoctorId());
                    return "redirect:/dashboard";
                })
                .orElseGet(() -> {
                    redirectAttributes.addFlashAttribute("error", "Invalid username or password");
                    return "redirect:/login";
                });
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session, Model model) {
        model.addAttribute("isAdmin", SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN));
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute RegisterRequest request, HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPassword(request.getPassword());
            user.setFullName(request.getFullName());

            if (SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
                UserRole requestedRole = request.getRole() == null ? UserRole.PATIENT : request.getRole();

                user.setRole(requestedRole);
                user.setLinkedPatientId(request.getLinkedPatientId());
                user.setLinkedDoctorId(request.getLinkedDoctorId());
            } else {
                user.setRole(UserRole.PATIENT);
                user.setLinkedPatientId(request.getLinkedPatientId());
                user.setLinkedDoctorId(null);
            }

            authenticationService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Registration successful. Please login.");
            return "redirect:/login";
        } catch (Exception exception) {
            redirectAttributes.addFlashAttribute("error", exception.getMessage());
            return "redirect:/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
