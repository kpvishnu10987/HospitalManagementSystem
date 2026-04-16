package com.hospital.management.pattern.strategy;

import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import com.hospital.management.model.Doctor;

@Component
public class DoctorSearchContext {

    private final Map<String, DoctorSearchStrategy> strategies;

    public DoctorSearchContext(Map<String, DoctorSearchStrategy> strategies) {
        this.strategies = strategies;
    }

    public List<Doctor> search(List<Doctor> allDoctors, String type, String query) {
        if (type == null || !strategies.containsKey(type)) {
            // Default to name search if type is unknown or missing
            return strategies.get("searchByNameStrategy").search(allDoctors, query);
        }
        return strategies.get(type).search(allDoctors, query);
    }
}
