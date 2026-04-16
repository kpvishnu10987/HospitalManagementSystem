package com.hospital.management.pattern.observer;

import com.hospital.management.model.Appointment;

public interface NotificationListener {
    void update(Appointment appointment, String message);
}
