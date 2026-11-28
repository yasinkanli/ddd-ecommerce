package com.yasinkanli.microservice.dddecommerce.payment.application;

import com.yasinkanli.microservice.dddecommerce.payment.domain.Payment;
import java.math.BigDecimal;
import java.time.Instant;

public record PaymentView(String paymentId, String orderId, String status, BigDecimal amount, String currency,
                          String failureReason, String refundReason, Instant createdAt) {

  static PaymentView from(Payment payment) {
    return new PaymentView(payment.id().toString(), payment.orderId().toString(), payment.status().name(),
        payment.amount().amount(), payment.amount().currency(),
        payment.failureReason(), payment.refundReason(), payment.createdAt());
  }
}
