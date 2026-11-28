package com.yasinkanli.microservice.dddecommerce.shipping.application;

import com.yasinkanli.microservice.dddecommerce.shipping.domain.DeliveryAddress;
import java.util.UUID;

public interface ShippingService {

  void onOrderPlaced(UUID orderId, DeliveryAddress address);

  void onStockReserved(UUID orderId);

  void onOrderCancelled(UUID orderId, String reason);

  ShipmentView dispatch(UUID orderId);

  ShipmentView deliver(UUID orderId);

  ShipmentView getByOrderId(UUID orderId);
}
