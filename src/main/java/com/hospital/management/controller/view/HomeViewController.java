package com.hospital.management.controller.view;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.hospital.management.config.SessionRoleUtil;

import jakarta.servlet.http.HttpSession;

@Controller
public class HomeViewController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!SessionRoleUtil.isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute("fullName", session.getAttribute("loggedInFullName"));
        model.addAttribute("username", session.getAttribute("loggedInUsername"));
        model.addAttribute("role", session.getAttribute("loggedInUserRole"));
        model.addAttribute("linkedPatientId", session.getAttribute(SessionRoleUtil.ATTR_LINKED_PATIENT_ID));
        model.addAttribute("linkedDoctorId", session.getAttribute(SessionRoleUtil.ATTR_LINKED_DOCTOR_ID));
        return "dashboard";
    }
}
