package com.yasinkanli.microservice.dddecommerce.order.infrastructure;

interface OrderInboundMessages {

  record PaymentCompleted(String orderId) {
  }

  record PaymentFailed(String orderId, String reason) {
  }

  record PaymentRefunded(String orderId, String reason) {
  }

  record ShipmentDispatched(String orderId, String trackingNumber) {
  }

  record ShipmentDelivered(String orderId) {
  }
}
