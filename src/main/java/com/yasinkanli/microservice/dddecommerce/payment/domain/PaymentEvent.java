package com.yasinkanli.microservice.dddecommerce.payment.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.time.Instant;
import java.util.UUID;

public sealed interface PaymentEvent extends DomainEvent {

  PaymentId paymentId();

  UUID orderId();

  record Completed(PaymentId paymentId, UUID orderId, Money amount, Instant occurredAt) implements PaymentEvent {
  }

  record Failed(PaymentId paymentId, UUID orderId, String reason, Instant occurredAt) implements PaymentEvent {
  }

  record Refunded(PaymentId paymentId, UUID orderId, Money amount, String reason, Instant occurredAt)
      implements PaymentEvent {
  }
}
