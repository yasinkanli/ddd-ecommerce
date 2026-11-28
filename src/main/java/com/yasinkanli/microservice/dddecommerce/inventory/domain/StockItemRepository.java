package com.yasinkanli.microservice.dddecommerce.inventory.domain;

import java.util.Optional;

public interface StockItemRepository {

  void save(StockItem stockItem);

  Optional<StockItem> findBySku(Sku sku);
}
