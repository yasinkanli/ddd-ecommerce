package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;

public record CustomerId(String value) {

  public CustomerId {
    value = Assert.notBlank(value, "Müşteri numarası");
  }
}
