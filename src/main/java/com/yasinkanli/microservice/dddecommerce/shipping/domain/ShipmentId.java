package com.yasinkanli.microservice.dddecommerce.shipping.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import java.util.UUID;

public record ShipmentId(UUID value) {

  public ShipmentId {
    Assert.notNull(value, "Gönderi numarası");
  }

  public static ShipmentId generate() {
    return new ShipmentId(UUID.randomUUID());
  }

  @Override
  public String toString() {
    return value.toString();
  }
}
