package com.hospital.management.pattern.observer;

import org.springframework.stereotype.Component;
import com.hospital.management.model.Appointment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
public class SmsNotificationListener implements NotificationListener {

    private static final Logger logger = LoggerFactory.getLogger(SmsNotificationListener.class);

    @Override
    public void update(Appointment appointment, String message) {
        logger.info("[SMS NOTIFICATION] Sending SMS to patient '{}' (Phone: {}) -> {}", 
                appointment.getPatient().getName(), 
                appointment.getPatient().getPhoneNumber(), 
                message);
    }
}
