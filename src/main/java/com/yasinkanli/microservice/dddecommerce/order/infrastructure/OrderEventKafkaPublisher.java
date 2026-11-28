package com.yasinkanli.microservice.dddecommerce.order.infrastructure;

import com.yasinkanli.microservice.dddecommerce.order.application.OrderEventPublisher;
import com.yasinkanli.microservice.dddecommerce.order.domain.OrderEvent;
import com.yasinkanli.microservice.dddecommerce.shared.domain.DomainEvent;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.KafkaEventSender;
import com.yasinkanli.microservice.dddecommerce.shared.infrastructure.messaging.Topics;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class OrderEventKafkaPublisher implements OrderEventPublisher {

  private final KafkaEventSender sender;

  OrderEventKafkaPublisher(KafkaEventSender sender) {
    this.sender = sender;
  }

  @Override
  public void publish(List<DomainEvent> events) {
    for (DomainEvent event : events) {
      if (event instanceof OrderEvent orderEvent) {
        publish(orderEvent);
      }
    }
  }

  private void publish(OrderEvent event) {
    switch (event) {
      case OrderEvent.Placed placed -> sender.send(Topics.ORDER_EVENTS, placed.orderId().toString(), "OrderPlaced",
          new OrderMessages.OrderPlaced(
              placed.orderId().toString(),
              placed.customerId().value(),
              placed.total().amount(),
              placed.total().currency(),
              placed.lines().stream()
                  .map(line -> new OrderMessages.Line(line.productId().value(), line.productName(), line.quantity(),
                      line.unitPrice().amount()))
                  .toList(),
              new OrderMessages.Address(placed.shippingAddress().recipientName(), placed.shippingAddress().city(),
                  placed.shippingAddress().district(), placed.shippingAddress().addressLine(),
                  placed.shippingAddress().postalCode()),
              placed.occurredAt()));
      case OrderEvent.Cancelled cancelled -> sender.send(Topics.ORDER_EVENTS, cancelled.orderId().toString(), "OrderCancelled",
          new OrderMessages.OrderCancelled(cancelled.orderId().toString(), cancelled.reason(), cancelled.occurredAt()));
      default -> { }
    }
  }
}
