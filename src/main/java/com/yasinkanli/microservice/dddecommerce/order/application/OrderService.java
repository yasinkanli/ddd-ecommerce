package com.yasinkanli.microservice.dddecommerce.order.application;

import com.yasinkanli.microservice.dddecommerce.order.api.dto.CancelRequest;
import com.yasinkanli.microservice.dddecommerce.order.api.dto.PlaceOrderRequest;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderId;

public interface OrderService {

  OrderId placeOrder(PlaceOrderRequest request);

  void cancelOrder(String orderId, CancelRequest request);

  OrderView getOrder(OrderId orderId);

  void onPaymentCompleted(OrderId orderId);

  void onPaymentFailed(OrderId orderId, String reason);

  void onPaymentRefunded(OrderId orderId, String reason);

  void onShipmentDispatched(OrderId orderId, String trackingNumber);

  void onShipmentDelivered(OrderId orderId);
}
