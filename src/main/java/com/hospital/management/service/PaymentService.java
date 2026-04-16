package com.hospital.management.service;

import java.math.BigDecimal;
import java.util.Optional;

import com.hospital.management.model.Payment;

public interface PaymentService {

    Payment makePayment(Long billId, BigDecimal amountPaid, String paymentMethod);

    Optional<Payment> getPaymentByBill(Long billId);

    Optional<Payment> getPaymentById(Long paymentId);
}
