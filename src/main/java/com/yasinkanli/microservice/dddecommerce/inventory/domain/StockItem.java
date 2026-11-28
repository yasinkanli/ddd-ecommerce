package com.yasinkanli.microservice.dddecommerce.inventory.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.AggregateRoot;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Assert;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class StockItem extends AggregateRoot<Sku> {

  private final Map<UUID, StockReservation> reservations = new LinkedHashMap<>();
  private int onHand;

  private StockItem(Sku sku) {
    super(sku);
  }

  public static StockItem create(Sku sku) {
    return new StockItem(sku);
  }

  public void restock(int quantity) {
    Assert.positive(quantity, "Stok adedi");
    onHand += quantity;
  }

  public void reserve(UUID orderId, int quantity) {
    Assert.positive(quantity, "Rezervasyon adedi");
    if (reservations.containsKey(orderId)) {
      return;
    }
    if (quantity > available()) {
      throw new InsufficientStockException(id(), quantity, available());
    }
    reservations.put(orderId, new StockReservation(orderId, quantity));
  }

  public void release(UUID orderId) {
    reservations.remove(orderId);
  }

  public void confirmShipment(UUID orderId) {
    StockReservation removed = reservations.remove(orderId);
    if (removed != null) {
      onHand -= removed.quantity();
    }
  }

  public int onHand() {
    return onHand;
  }

  public int reserved() {
    return reservations.values().stream().mapToInt(StockReservation::quantity).sum();
  }

  public int available() {
    return onHand - reserved();
  }
}
