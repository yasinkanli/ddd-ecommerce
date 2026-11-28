package com.yasinkanli.microservice.dddecommerce.shipping.infrastructure;

import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.KafkaEventSender;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import com.yasinkanli.microservice.dddecommerce.shipping.application.ShippingEventPublisher;
import com.yasinkanli.microservice.dddecommerce.shipping.domain.ShipmentEvent;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class ShippingEventKafkaPublisher implements ShippingEventPublisher {

  private final KafkaEventSender sender;

  ShippingEventKafkaPublisher(KafkaEventSender sender) {
    this.sender = sender;
  }

  @Override
  public void publish(List<DomainEvent> events) {
    for (DomainEvent event : events) {
      if (event instanceof ShipmentEvent shipmentEvent) {
        publish(shipmentEvent);
      }
    }
  }

  private void publish(ShipmentEvent event) {
    String key = event.orderId().toString();
    switch (event) {
      case ShipmentEvent.Dispatched dispatched -> sender.send(Topics.SHIPPING_EVENTS, key, "ShipmentDispatched",
          new ShippingMessages.ShipmentDispatched(key, dispatched.shipmentId().toString(), dispatched.trackingNumber().value(),
              dispatched.occurredAt()));
      case ShipmentEvent.Delivered delivered -> sender.send(Topics.SHIPPING_EVENTS, key, "ShipmentDelivered",
          new ShippingMessages.ShipmentDelivered(key, delivered.shipmentId().toString(), delivered.occurredAt()));
    }
  }
}
