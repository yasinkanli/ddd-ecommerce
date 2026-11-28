package com.yasinkanli.microservice.dddecommerce.shipping.infrastructure;

import com.yasinkanli.microservice.dddecommerce.shipping.domain.Shipment;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.ShipmentRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryShipmentRepository implements ShipmentRepository {

  private final Map<UUID, Shipment> byOrderId = new ConcurrentHashMap<>();

  @Override
  public void save(Shipment shipment) {
    byOrderId.put(shipment.orderId(), shipment);
  }

  @Override
  public Optional<Shipment> findByOrderId(UUID orderId) {
    return Optional.ofNullable(byOrderId.get(orderId));
  }
}
