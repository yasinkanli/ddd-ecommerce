package com.yasinkanli.microservice.dddecommerce.shipping.application;

import com.yasinkanli.microservice.dddecommerce.shipping.domain.DeliveryAddress;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.Shipment;
import java.time.Instant;

public record ShipmentView(String shipmentId, String orderId, String status, String trackingNumber,
                           DeliveryAddress address, Instant createdAt) {

  static ShipmentView from(Shipment shipment) {
    return new ShipmentView(shipment.id().toString(), shipment.orderId().toString(), shipment.status().name(),
        shipment.trackingNumber() == null ? null : shipment.trackingNumber().value(),
        shipment.address(), shipment.createdAt());
  }
}
