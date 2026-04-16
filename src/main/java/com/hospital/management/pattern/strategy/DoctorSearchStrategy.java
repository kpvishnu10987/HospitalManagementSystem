package com.hospital.management.pattern.strategy;

import java.util.List;
import com.hospital.management.model.Doctor;

public interface DoctorSearchStrategy {
    List<Doctor> search(List<Doctor> allDoctors, String query);
}
