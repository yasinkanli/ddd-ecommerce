package com.yasinkanli.microservice.dddecommerce.inventory.infrastructure;

import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.StockItem;
import com.yasinkanli.microservice.dddecommerce.inventory.domain.StockItemRepository;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Repository;

@Repository
class InMemoryStockItemRepository implements StockItemRepository {

  private final Map<Sku, StockItem> store = new ConcurrentHashMap<>();

  @Override
  public void save(StockItem stockItem) {
    store.put(stockItem.id(), stockItem);
  }

  @Override
  public Optional<StockItem> findBySku(Sku sku) {
    return Optional.ofNullable(store.get(sku));
  }
}
