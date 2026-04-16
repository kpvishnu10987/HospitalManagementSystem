package com.hospital.management.pattern.observer;

import org.springframework.stereotype.Component;
import com.hospital.management.model.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class EmailNotificationListener implements NotificationListener {

    private static final Logger logger = LoggerFactory.getLogger(EmailNotificationListener.class);

    @Override
    public void update(Appointment appointment, String message) {
        logger.info("[EMAIL NOTIFICATION] Sending email to patient '{}' (Email: {}) -> {}", 
                appointment.getPatient().getName(), 
                appointment.getPatient().getName().toLowerCase() + "@example.com", 
                message);
    }
}
