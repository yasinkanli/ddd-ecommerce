package com.yasinkanli.microservice.dddecommerce.shipping.domain;

import java.util.Optional;
import java.util.UUID;

public interface ShipmentRepository {

  void save(Shipment shipment);

  Optional<Shipment> findByOrderId(UUID orderId);
}
