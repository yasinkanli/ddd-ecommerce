package com.yasinkanli.microservice.dddecommerce.shipping.application;

import java.util.Optional;
import java.util.UUID;

public interface DeliveryRequestRepository {

  void save(DeliveryRequest request);

  Optional<DeliveryRequest> findByOrderId(UUID orderId);
}
