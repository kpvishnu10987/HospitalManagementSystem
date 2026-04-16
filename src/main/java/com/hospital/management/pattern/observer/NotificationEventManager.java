package com.hospital.management.pattern.observer;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;
import com.hospital.management.model.Appointment;

@Component
public class NotificationEventManager {

    private final List<NotificationListener> listeners = new ArrayList<>();

    public NotificationEventManager(List<NotificationListener> registeredListeners) {
        if (registeredListeners != null) {
            this.listeners.addAll(registeredListeners);
        }
    }

    public void subscribe(NotificationListener listener) {
        listeners.add(listener);
    }

    public void unsubscribe(NotificationListener listener) {
        listeners.remove(listener);
    }

    public void notify(Appointment appointment, String message) {
        for (NotificationListener listener : listeners) {
            listener.update(appointment, message);
        }
    }
}
