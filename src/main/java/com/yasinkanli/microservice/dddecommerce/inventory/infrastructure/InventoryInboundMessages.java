package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import java.util.List;

interface InventoryInboundMessages {

  record OrderPlaced(String orderId, List<Line> lines) {
  }

  record Line(String productId, int quantity) {
  }

  record OrderCancelled(String orderId) {
  }

  record PaymentCompleted(String orderId) {
  }

  record ShipmentDispatched(String orderId) {
  }
}
