package com.hospital.management.controller.api;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hospital.management.config.SessionRoleUtil;
import com.hospital.management.dto.LoginRequest;
import com.hospital.management.dto.RegisterRequest;
import com.hospital.management.model.User;
import com.hospital.management.model.UserRole;
import com.hospital.management.service.AuthenticationService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthRestController {

    private final AuthenticationService authenticationService;

    public AuthRestController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        return authenticationService.login(request.getUsername(), request.getPassword())
                .map(user -> {
                    session.setAttribute("loggedInUserId", user.getId());
                    session.setAttribute("loggedInUsername", user.getUsername());
                    session.setAttribute("loggedInUserRole", user.getRole().name());
                    session.setAttribute("loggedInFullName", user.getFullName());
                    session.setAttribute(SessionRoleUtil.ATTR_LINKED_PATIENT_ID, user.getLinkedPatientId());
                    session.setAttribute(SessionRoleUtil.ATTR_LINKED_DOCTOR_ID, user.getLinkedDoctorId());

                    Map<String, Object> response = new LinkedHashMap<>();
                    response.put("message", "Login successful");
                    response.put("username", user.getUsername());
                    response.put("role", user.getRole());
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Invalid username or password")));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request, HttpSession session) {
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setFullName(request.getFullName());

        if (SessionRoleUtil.hasAnyRole(session, UserRole.ADMIN)) {
            UserRole requestedRole = request.getRole() == null ? UserRole.PATIENT : request.getRole();

            if (requestedRole == UserRole.PATIENT && request.getLinkedPatientId() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Linked Patient ID is required for PATIENT users"));
            }
            if (requestedRole == UserRole.DOCTOR && request.getLinkedDoctorId() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Linked Doctor ID is required for DOCTOR users"));
            }

            user.setRole(requestedRole);
            user.setLinkedPatientId(request.getLinkedPatientId());
            user.setLinkedDoctorId(request.getLinkedDoctorId());
        } else {
            user.setRole(UserRole.PATIENT);

            if (request.getLinkedPatientId() == null) {
                return ResponseEntity.badRequest()
                        .body(Map.of("message", "Linked Patient ID is required to create a PATIENT account"));
            }

            user.setLinkedPatientId(request.getLinkedPatientId());
            user.setLinkedDoctorId(null);
        }

        User savedUser = authenticationService.registerUser(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "User registered successfully");
        response.put("userId", savedUser.getId());
        response.put("username", savedUser.getUsername());
        response.put("role", savedUser.getRole());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object userId = session.getAttribute("loggedInUserId");
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "No active session"));
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("userId", userId);
        response.put("username", session.getAttribute("loggedInUsername"));
        response.put("role", session.getAttribute("loggedInUserRole"));
        response.put("fullName", session.getAttribute("loggedInFullName"));
        return ResponseEntity.ok(response);
    }
}
