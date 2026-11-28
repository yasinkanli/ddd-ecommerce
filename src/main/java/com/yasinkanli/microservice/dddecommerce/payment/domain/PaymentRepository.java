package com.yasinkanli.microservice.dddecommerce.payment.domain;

import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository {

  void save(Payment payment);

  Optional<Payment> findByOrderId(UUID orderId);
}
