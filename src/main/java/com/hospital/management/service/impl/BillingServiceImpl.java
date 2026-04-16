package com.hospital.management.service.impl;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.management.model.Appointment;
import com.hospital.management.model.Bill;
import com.hospital.management.pattern.builder.BillBuilder;
import com.hospital.management.repository.AppointmentRepository;
import com.hospital.management.repository.BillRepository;
import com.hospital.management.service.BillingService;

@Service
@Transactional(readOnly = true)
public class BillingServiceImpl implements BillingService {

    private final BillRepository billRepository;
    private final AppointmentRepository appointmentRepository;

    public BillingServiceImpl(BillRepository billRepository, AppointmentRepository appointmentRepository) {
        this.billRepository = billRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public Bill generateBill(Long appointmentId, BigDecimal consultationFee, BigDecimal medicineFee, BigDecimal labFee) {
        if (billRepository.findByAppointmentId(appointmentId).isPresent()) {
            throw new IllegalStateException("Bill already exists for this appointment");
        }

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));

        Bill bill = new BillBuilder()
            .withAppointment(appointment)
            .withPatient(appointment.getPatient())
            .withConsultationFee(consultationFee)
            .withMedicineFee(medicineFee)
            .withLabFee(labFee)
            .build();

        return billRepository.save(bill);
    }

    @Override
    public Optional<Bill> getBillByAppointment(Long appointmentId) {
        return billRepository.findByAppointmentId(appointmentId);
    }

    @Override
    public Optional<Bill> getBillById(Long billId) {
        return billRepository.findById(billId);
    }
}
