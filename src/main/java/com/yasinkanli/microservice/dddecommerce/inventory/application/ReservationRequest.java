package com.yasinkanli.microservice.dddecommerce.inventory.application;

import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import java.util.List;
import java.util.UUID;

public record ReservationRequest(UUID orderId, List<Line> lines) {

  public record Line(Sku sku, int quantity) {
  }
}
