package com.hospital.management.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.MedicalRecord;
import com.hospital.management.pattern.singleton.MedicalRecordAccessManager;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.repository.MedicalRecordRepository;
import com.hospital.management.service.MedicalRecordService;

@Service
@Transactional(readOnly = true)
public class MedicalRecordServiceImpl implements MedicalRecordService {

    private final MedicalRecordRepository medicalRecordRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicalRecordAccessManager accessManager = MedicalRecordAccessManager.getInstance();

    public MedicalRecordServiceImpl(MedicalRecordRepository medicalRecordRepository,
            AppointmentRepository appointmentRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public MedicalRecord createOrUpdateRecord(Long appointmentId, String diagnosis, String prescription, String notes) {
        accessManager.registerAccess(appointmentId);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        MedicalRecord record = medicalRecordRepository.findByAppointmentId(appointmentId)
                .orElseGet(MedicalRecord::new);

        record.setAppointment(appointment);
        record.setPatient(appointment.getPatient());
        record.setDoctor(appointment.getDoctor());
        record.setDiagnosis(diagnosis);
        record.setPrescription(prescription);
        record.setNotes(notes);

        return medicalRecordRepository.save(record);
    }

    @Override
    public List<MedicalRecord> getRecordsForPatient(Long patientId) {
        return medicalRecordRepository.findByPatientId(patientId);
    }

    @Override
    public Optional<MedicalRecord> getByAppointment(Long appointmentId) {
        return medicalRecordRepository.findByAppointmentId(appointmentId);
    }
}
