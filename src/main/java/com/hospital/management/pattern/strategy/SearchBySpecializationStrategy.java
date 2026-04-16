package com.hospital.management.pattern.strategy;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import com.hospital.management.model.Doctor;

@Component("searchBySpecializationStrategy")
public class SearchBySpecializationStrategy implements DoctorSearchStrategy {

    @Override
    public List<Doctor> search(List<Doctor> allDoctors, String query) {
        if (query == null || query.trim().isEmpty()) {
            return allDoctors;
        }
        return allDoctors.stream()
                .filter(doctor -> doctor.getSpecialization().toLowerCase().contains(query.toLowerCase()))
                .collect(Collectors.toList());
    }
}
