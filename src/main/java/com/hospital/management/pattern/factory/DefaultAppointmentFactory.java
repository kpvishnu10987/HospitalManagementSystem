package com.hospital.management.pattern.factory;

import java.time.LocalDate;

import org.springframework.stereotype.Component;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.AppointmentStatus;
import com.hospital.management.model.AppointmentType;
import com.hospital.management.model.Doctor;
import com.hospital.management.model.Patient;

@Component
public class DefaultAppointmentFactory implements AppointmentFactory {

    @Override
    public Appointment createAppointment(Patient patient, Doctor doctor, AppointmentType appointmentType,
            LocalDate appointmentDate, String appointmentTime, String symptoms) {

        Appointment appointment = new Appointment();
        appointment.setPatient(patient);
        appointment.setDoctor(doctor);
        appointment.setAppointmentType(appointmentType);
        appointment.setAppointmentDate(appointmentDate);
        appointment.setAppointmentTime(appointmentTime);
        appointment.setSymptoms(symptoms);
        appointment.setStatus(AppointmentStatus.BOOKED);

        return appointment;
    }
}
