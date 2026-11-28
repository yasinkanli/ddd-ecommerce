package com.yasinkanli.microservice.dddecommerce.payment.infrastructure;

import java.math.BigDecimal;
import java.time.Instant;

interface PaymentMessages {

  record PaymentCompleted(String orderId, String paymentId, BigDecimal amount, String currency, Instant occurredAt) {
  }

  record PaymentFailed(String orderId, String paymentId, String reason, Instant occurredAt) {
  }

  record PaymentRefunded(String orderId, String paymentId, BigDecimal amount, String currency, String reason,
                         Instant occurredAt) {
  }
}
