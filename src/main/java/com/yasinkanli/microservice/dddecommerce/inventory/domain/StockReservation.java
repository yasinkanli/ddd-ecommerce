package com.yasinkanli.microservice.dddecommerce.inventory.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Entity;
import java.util.UUID;

class StockReservation extends Entity<UUID> {

  private final int quantity;

  StockReservation(UUID orderId, int quantity) {
    super(orderId);
    this.quantity = quantity;
  }

  int quantity() {
    return quantity;
  }
}
