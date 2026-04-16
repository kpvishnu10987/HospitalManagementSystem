package com.hospital.management.service.impl;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hospital.management.model.Bill;
import com.hospital.management.model.BillStatus;
import com.hospital.management.model.Payment;
import com.hospital.management.model.PaymentStatus;
import com.hospital.management.repository.BillRepository;
import com.hospital.management.repository.PaymentRepository;
import com.hospital.management.service.PaymentService;

@Service
@Transactional(readOnly = true)
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final BillRepository billRepository;

    public PaymentServiceImpl(PaymentRepository paymentRepository, BillRepository billRepository) {
        this.paymentRepository = paymentRepository;
        this.billRepository = billRepository;
    }

    @Override
    @Transactional
    public Payment makePayment(Long billId, BigDecimal amountPaid, String paymentMethod) {
        if (paymentRepository.findByBillId(billId).isPresent()) {
            throw new IllegalStateException("Payment already exists for this bill");
        }

        Bill bill = billRepository.findById(billId)
                .orElseThrow(() -> new IllegalArgumentException("Bill not found"));

        Payment payment = new Payment();
        payment.setBill(bill);
        payment.setAmountPaid(amountPaid);
        payment.setPaymentMethod(paymentMethod);
        payment.setStatus(PaymentStatus.SUCCESS);

        Payment savedPayment = paymentRepository.save(payment);

        bill.setStatus(BillStatus.PAID);
        billRepository.save(bill);

        return savedPayment;
    }

    @Override
    public Optional<Payment> getPaymentByBill(Long billId) {
        return paymentRepository.findByBillId(billId);
    }

    @Override
    public Optional<Payment> getPaymentById(Long paymentId) {
        return paymentRepository.findById(paymentId);
    }
}
