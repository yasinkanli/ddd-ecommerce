package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import com.yasinkanli.microservice.dddecommerce.inventory.application.ReservationRequest;
import com.yasinkanli.microservice.dddecommerce.inventory.application.ReservationRequestRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryReservationRequestRepository implements ReservationRequestRepository {

  private final Map<UUID, ReservationRequest> store = new ConcurrentHashMap<>();

  @Override
  public void save(ReservationRequest request) {
    store.put(request.orderId(), request);
  }

  @Override
  public Optional<ReservationRequest> findByOrderId(UUID orderId) {
    return Optional.ofNullable(store.get(orderId));
  }
}
