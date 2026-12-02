package com.yasinkanli.microservice.dddecommerce.inventory.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import java.util.Locale;

public record Sku(String value) {

  public Sku {
    value = Assert.notBlank(value, "SKU").toUpperCase(Locale.ROOT);
  }
}
