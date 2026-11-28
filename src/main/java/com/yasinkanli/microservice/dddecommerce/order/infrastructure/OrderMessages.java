package com.yasinkanli.microservice.dddecommerce.order.infrastructure;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

interface OrderMessages {

  record OrderPlaced(String orderId, String customerId, BigDecimal totalAmount, String currency,
                     List<Line> lines, Address shippingAddress, Instant occurredAt) {
  }

  record Line(String productId, String productName, int quantity, BigDecimal unitPrice) {
  }

  record Address(String recipientName, String city, String district, String addressLine, String postalCode) {
  }

  record OrderCancelled(String orderId, String reason, Instant occurredAt) {
  }
}
