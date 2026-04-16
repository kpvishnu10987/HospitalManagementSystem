package com.hospital.management.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.AppointmentType;

public interface AppointmentService {

    Appointment bookAppointment(Long patientId, Long doctorId, AppointmentType appointmentType, LocalDate appointmentDate,
            String appointmentTime, String symptoms);

    List<Appointment> getAppointmentsForPatient(Long patientId);

    List<Appointment> getAllAppointments();

    Optional<Appointment> markAppointmentCompleted(Long appointmentId);
}
