package com.yasinkanli.microservice.dddecommerce.inventory.application;

import com.yasinkanli.microservice.dddecommerce.inventory.domain.Sku;
import java.util.List;
import java.util.UUID;

public interface InventoryService {

  StockItemView receiveStock(Sku sku, int quantity);

  StockItemView getStock(Sku sku);

  void onOrderPlaced(UUID orderId, List<ReservationRequest.Line> lines);

  void onPaymentCompleted(UUID orderId);

  void onOrderCancelled(UUID orderId);

  void onShipmentDispatched(UUID orderId);
}
