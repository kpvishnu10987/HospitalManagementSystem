package com.hospital.management.pattern.singleton;

import java.util.concurrent.atomic.AtomicLong;

public final class MedicalRecordAccessManager {

    private static final MedicalRecordAccessManager INSTANCE = new MedicalRecordAccessManager();

    private final AtomicLong accessCounter = new AtomicLong(0);

    private MedicalRecordAccessManager() {
    }

    public static MedicalRecordAccessManager getInstance() {
        return INSTANCE;
    }

    public long registerAccess(Long appointmentId) {
        return accessCounter.incrementAndGet();
    }

    public long getAccessCount() {
        return accessCounter.get();
    }
}
