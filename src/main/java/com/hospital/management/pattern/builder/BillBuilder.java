package com.hospital.management.pattern.builder;

import java.math.BigDecimal;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.Bill;
import com.hospital.management.model.BillStatus;
import com.hospital.management.model.Patient;

public class BillBuilder {

    private final Bill bill;

    private BigDecimal consultationFee = BigDecimal.ZERO;
    private BigDecimal medicineFee = BigDecimal.ZERO;
    private BigDecimal labFee = BigDecimal.ZERO;

    public BillBuilder() {
        this.bill = new Bill();
    }

    public BillBuilder withPatient(Patient patient) {
        bill.setPatient(patient);
        return this;
    }

    public BillBuilder withAppointment(Appointment appointment) {
        bill.setAppointment(appointment);
        return this;
    }

    public BillBuilder withConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
        return this;
    }

    public BillBuilder withMedicineFee(BigDecimal medicineFee) {
        this.medicineFee = medicineFee;
        return this;
    }

    public BillBuilder withLabFee(BigDecimal labFee) {
        this.labFee = labFee;
        return this;
    }

    public Bill build() {
        bill.setConsultationFee(consultationFee);
        bill.setMedicineFee(medicineFee);
        bill.setLabFee(labFee);
        bill.setTotalAmount(consultationFee.add(medicineFee).add(labFee));
        bill.setStatus(BillStatus.GENERATED);
        return bill;
    }
}
