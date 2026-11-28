package com.yasinkanli.microservice.dddecommerce.shipping.infrastructure;

import com.yasinkanli.microservice.dddecommerce.shipping.application.DeliveryRequest;
import com.yasinkanli.microservice.dddecommerce.shipping.application.DeliveryRequestRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryDeliveryRequestRepository implements DeliveryRequestRepository {

  private final Map<UUID, DeliveryRequest> store = new ConcurrentHashMap<>();

  @Override
  public void save(DeliveryRequest request) {
    store.put(request.orderId(), request);
  }

  @Override
  public Optional<DeliveryRequest> findByOrderId(UUID orderId) {
    return Optional.ofNullable(store.get(orderId));
  }
}
