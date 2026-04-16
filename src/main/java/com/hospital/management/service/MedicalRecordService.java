package com.hospital.management.service;

import java.util.List;
import java.util.Optional;

import com.hospital.management.model.MedicalRecord;

public interface MedicalRecordService {

    MedicalRecord createOrUpdateRecord(Long appointmentId, String diagnosis, String prescription, String notes);

    List<MedicalRecord> getRecordsForPatient(Long patientId);

    Optional<MedicalRecord> getByAppointment(Long appointmentId);
}
