package com.yasinkanli.microservice.dddecommerce.inventory.application;

import com.yasinkanli.microservice.dddecommerce.inventory.domain.StockItem;

public record StockItemView(String sku, int onHand, int reserved, int available) {

  static StockItemView from(StockItem item) {
    return new StockItemView(item.id().value(), item.onHand(), item.reserved(), item.available());
  }
}
