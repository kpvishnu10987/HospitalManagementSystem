package com.hospital.management.config;

import java.util.Arrays;
import java.util.Objects;

import com.hospital.management.model.UserRole;

import jakarta.servlet.http.HttpSession;

public final class SessionRoleUtil {

    public static final String ATTR_USER_ID = "loggedInUserId";
    public static final String ATTR_USERNAME = "loggedInUsername";
    public static final String ATTR_ROLE = "loggedInUserRole";
    public static final String ATTR_FULL_NAME = "loggedInFullName";
    public static final String ATTR_LINKED_PATIENT_ID = "loggedInLinkedPatientId";
    public static final String ATTR_LINKED_DOCTOR_ID = "loggedInLinkedDoctorId";

    private SessionRoleUtil() {
    }

    public static boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute(ATTR_USER_ID) != null;
    }

    public static UserRole getRole(HttpSession session) {
        if (session == null) {
            return null;
        }

        Object roleAttr = session.getAttribute(ATTR_ROLE);
        if (roleAttr == null) {
            return null;
        }

        if (roleAttr instanceof UserRole userRole) {
            return userRole;
        }

        try {
            return UserRole.valueOf(roleAttr.toString());
        } catch (Exception ignored) {
            return null;
        }
    }

    public static boolean hasAnyRole(HttpSession session, UserRole... allowedRoles) {
        if (!isLoggedIn(session)) {
            return false;
        }

        UserRole role = getRole(session);
        if (role == null || allowedRoles == null || allowedRoles.length == 0) {
            return false;
        }

        return Arrays.stream(allowedRoles)
                .filter(Objects::nonNull)
                .anyMatch(allowed -> allowed == role);
    }

    public static Long getLinkedPatientId(HttpSession session) {
        return getLong(session, ATTR_LINKED_PATIENT_ID);
    }

    public static Long getLinkedDoctorId(HttpSession session) {
        return getLong(session, ATTR_LINKED_DOCTOR_ID);
    }

    private static Long getLong(HttpSession session, String key) {
        if (session == null) {
            return null;
        }

        Object value = session.getAttribute(key);
        if (value == null) {
            return null;
        }

        if (value instanceof Long longValue) {
            return longValue;
        }

        if (value instanceof Integer intValue) {
            return intValue.longValue();
        }

        if (value instanceof Number numberValue) {
            return numberValue.longValue();
        }

        try {
            return Long.parseLong(value.toString());
        } catch (Exception ignored) {
            return null;
        }
    }
}
