package com.yasinkanli.microservice.dddecommerce.inventory.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import java.time.Instant;
import java.util.UUID;

public sealed interface InventoryEvent extends DomainEvent {

  record OrderStockReserved(UUID orderId, Instant occurredAt) implements InventoryEvent {
  }

  record OrderStockReservationFailed(UUID orderId, String reason, Instant occurredAt) implements InventoryEvent {
  }
}
