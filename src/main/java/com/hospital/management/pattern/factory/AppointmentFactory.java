package com.hospital.management.pattern.factory;

import java.time.LocalDate;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.AppointmentType;
import com.hospital.management.model.Doctor;
import com.hospital.management.model.Patient;

public interface AppointmentFactory {

    Appointment createAppointment(Patient patient, Doctor doctor, AppointmentType appointmentType,
            LocalDate appointmentDate, String appointmentTime, String symptoms);
}
