package com.yasinkanli.microservice.dddecommerce.order.application;

import com.yasinkanli.microservice.dddecommerce.order.domain.Order;
import com.yasinkanli.microservice.dddecommerce.order.domain.ShippingAddress;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderView(String orderId, String customerId, String status, BigDecimal total, String currency,
                        List<LineView> lines, ShippingAddress shippingAddress, String trackingNumber,
                        String cancellationReason, Instant createdAt) {

  public record LineView(String productId, String productName, int quantity, BigDecimal unitPrice, BigDecimal total) {
  }

  static OrderView from(Order order) {
    return new OrderView(
        order.id().toString(),
        order.customerId().value(),
        order.status().name(),
        order.total().amount(),
        order.total().currency(),
        order.lines().stream()
            .map(line -> new LineView(line.productId().value(), line.productName(), line.quantity(),
                line.unitPrice().amount(), line.total().amount()))
            .toList(),
        order.shippingAddress(),
        order.trackingNumber(),
        order.cancellationReason(),
        order.createdAt());
  }
}
