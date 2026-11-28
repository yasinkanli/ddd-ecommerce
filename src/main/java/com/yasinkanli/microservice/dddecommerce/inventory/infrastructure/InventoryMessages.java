package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import java.time.Instant;

interface InventoryMessages {

  record StockReserved(String orderId, Instant occurredAt) {
  }

  record StockReservationFailed(String orderId, String reason, Instant occurredAt) {
  }
}
