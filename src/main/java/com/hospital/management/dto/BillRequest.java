package com.hospital.management.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotNull;

public class BillRequest {

    @NotNull
    private Long appointmentId;

    @NotNull
    private BigDecimal consultationFee;

    @NotNull
    private BigDecimal medicineFee;

    @NotNull
    private BigDecimal labFee;

    public Long getAppointmentId() {
        return appointmentId;
    }

    public void setAppointmentId(Long appointmentId) {
        this.appointmentId = appointmentId;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public BigDecimal getMedicineFee() {
        return medicineFee;
    }

    public void setMedicineFee(BigDecimal medicineFee) {
        this.medicineFee = medicineFee;
    }

    public BigDecimal getLabFee() {
        return labFee;
    }

    public void setLabFee(BigDecimal labFee) {
        this.labFee = labFee;
    }
}
