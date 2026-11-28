package com.yasinkanli.microservice.dddecommerce.payment.infrastructure;

import com.yasinkanli.microservice.dddecommerce.payment.domain.Payment;
import com.yasinkanli.microservice.dddecommerce.payment.domain.PaymentRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryPaymentRepository implements PaymentRepository {

  private final Map<UUID, Payment> byOrderId = new ConcurrentHashMap<>();

  @Override
  public void save(Payment payment) {
    byOrderId.put(payment.orderId(), payment);
  }

  @Override
  public Optional<Payment> findByOrderId(UUID orderId) {
    return Optional.ofNullable(byOrderId.get(orderId));
  }
}
