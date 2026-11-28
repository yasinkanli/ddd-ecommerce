package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;

public record ProductId(String value) {

  public ProductId {
    value = Assert.notBlank(value, "Ürün kodu");
  }
}
