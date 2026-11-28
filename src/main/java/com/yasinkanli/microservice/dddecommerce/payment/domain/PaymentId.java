package com.yasinkanli.microservice.dddecommerce.payment.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import java.util.UUID;

public record PaymentId(UUID value) {

  public PaymentId {
    Assert.notNull(value, "Ödeme numarası");
  }

  public static PaymentId generate() {
    return new PaymentId(UUID.randomUUID());
  }

  @Override
  public String toString() {
    return value.toString();
  }
}
