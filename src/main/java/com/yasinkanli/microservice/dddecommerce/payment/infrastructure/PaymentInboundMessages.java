package com.yasinkanli.microservice.dddecommerce.payment.infrastructure;

import java.math.BigDecimal;

interface PaymentInboundMessages {

  record OrderPlaced(String orderId, BigDecimal totalAmount, String currency) {
  }

  record OrderCancelled(String orderId, String reason) {
  }

  record StockReservationFailed(String orderId, String reason) {
  }
}
