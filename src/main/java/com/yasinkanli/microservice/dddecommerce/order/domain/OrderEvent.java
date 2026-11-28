package com.yasinkanli.microservice.dddecommerce.order.domain;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import com.yasinkanli.microservice.dddecommerce.shared.domain.Money;
import java.time.Instant;
import java.util.List;

public sealed interface OrderEvent extends DomainEvent {

  OrderId orderId();

  record LineSnapshot(ProductId productId, String productName, int quantity, Money unitPrice) {
  }

  record Placed(OrderId orderId, CustomerId customerId, Money total, List<LineSnapshot> lines,
                ShippingAddress shippingAddress, Instant occurredAt) implements OrderEvent {
  }

  record Paid(OrderId orderId, Instant occurredAt) implements OrderEvent {
  }

  record Shipped(OrderId orderId, String trackingNumber, Instant occurredAt) implements OrderEvent {
  }

  record Delivered(OrderId orderId, Instant occurredAt) implements OrderEvent {
  }

  record Cancelled(OrderId orderId, String reason, Instant occurredAt) implements OrderEvent {
  }
}
