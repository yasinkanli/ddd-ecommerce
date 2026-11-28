package com.yasinkanli.microservice.dddecommerce.inventory.application;

import java.util.Optional;
import java.util.UUID;

public interface ReservationRequestRepository {

  void save(ReservationRequest request);

  Optional<ReservationRequest> findByOrderId(UUID orderId);
}
