package com.yasinkanli.microservice.dddecommerce.shipping.infrastructure;

import java.time.Instant;

interface ShippingMessages {

  record ShipmentDispatched(String orderId, String shipmentId, String trackingNumber, Instant occurredAt) {
  }

  record ShipmentDelivered(String orderId, String shipmentId, Instant occurredAt) {
  }
}
