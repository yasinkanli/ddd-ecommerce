package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import java.util.UUID;

public record OrderId(UUID value) {

  public OrderId {
    Assert.notNull(value, "Sipariş numarası");
  }

  public static OrderId generate() {
    return new OrderId(UUID.randomUUID());
  }

  public static OrderId of(String value) {
    try {
      return new OrderId(UUID.fromString(Assert.notBlank(value, "Sipariş numarası")));
    } catch (IllegalArgumentException exception) {
      throw new DomainException("Geçersiz sipariş numarası: " + value);
    }
  }

  @Override
  public String toString() {
    return value.toString();
  }
}
