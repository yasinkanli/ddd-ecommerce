package com.yasinkanli.microservice.dddecommerce.shipping.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import java.time.Instant;
import java.util.UUID;

public sealed interface ShipmentEvent extends DomainEvent {

  UUID orderId();

  record Dispatched(ShipmentId shipmentId, UUID orderId, TrackingNumber trackingNumber, Instant occurredAt)
      implements ShipmentEvent {
  }

  record Delivered(ShipmentId shipmentId, UUID orderId, Instant occurredAt) implements ShipmentEvent {
  }
}
