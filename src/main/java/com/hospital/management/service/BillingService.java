package com.hospital.management.service;

import java.math.BigDecimal;
import java.util.Optional;

import com.hospital.management.model.Bill;

public interface BillingService {

    Bill generateBill(Long appointmentId, BigDecimal consultationFee, BigDecimal medicineFee, BigDecimal labFee);

    Optional<Bill> getBillByAppointment(Long appointmentId);

    Optional<Bill> getBillById(Long billId);
}
