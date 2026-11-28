package com.yasinkanli.microservice.dddecommerce.inventory.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainException;

public class InsufficientStockException extends DomainException {

  public InsufficientStockException(Sku sku, int requested, int available) {
    super("Yetersiz stok: %s için %d adet istendi, %d adet mevcut".formatted(sku.value(), requested, available));
  }
}
